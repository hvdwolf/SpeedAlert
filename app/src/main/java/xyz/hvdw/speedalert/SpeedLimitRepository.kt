package xyz.hvdw.speedalert

import android.content.Context
import android.content.Intent
import android.location.Geocoder
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SpeedLimitResult(
    val speedKmh: Int,
    val roadLimitWithoutUnit: Int,
    val source: String
)

class SpeedLimitRepository(private val context: Context) {

    private val web = WebViewFetcher(context)
    private val settings = SettingsManager(context)
    private val tomTom = TomTomDataSource(settings, ::log)

    private val mphCountries = setOf("GB", "LR", "MM", "US")

    // Multiple Overpass servers for reliability. 
    //Shuffle them to not overload them and get blocked
    private fun overpassServers(): List<String> {
        return listOf(
            "https://overpass-api.de/api/interpreter",
            "https://lz4.overpass-api.de/api/interpreter",
            "https://overpass.openstreetmap.fr/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter",
            "https://overpass.osm.ch/api/interpreter"
        ).shuffled()
    }


    private var lastOverpassCall = 0L

    fun getTomTomSpeedLimit(lat: Double, lon: Double, heading: Double? = null): Int? =
        tomTom.getSpeedLimit(lat, lon, heading)

    fun getTomTomNearbyCameras(
        lat: Double,
        lon: Double,
        radiusMeters: Int
    ): List<CameraHit>? =
        tomTom.getNearbyCameras(lat, lon, radiusMeters)

    private fun canCallOverpass(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastOverpassCall < 5_000) {
            return false
        }
        lastOverpassCall = now
        return true
    }


    fun getSpeedLimit(lat: Double, lon: Double, radius: Int): SpeedLimitResult {
        log("Repo: start lookup for $lat,$lon (radius=$radius)")

        // Detect country once, early
        val country = detectCountry(lat, lon)

        // 1) RAW OVERPASS (multi-server)
        val rawOverpass = tryRawOverpass(lat, lon, radius)
        if (rawOverpass > 0) {
            return SpeedLimitResult(-1, rawOverpass, "raw-overpass:${country ?: "unknown"}")
        }

        // 2) RAW NOMINATIM (country only)
        val rawCountry = tryRawNominatim(lat, lon)
        if (rawCountry != null) {
            return SpeedLimitResult(-1, -1, "raw-nominatim:$rawCountry")
        }

        // 3) WEBVIEW OVERPASS (multi-server)
        val webOverpass = tryWebOverpass(lat, lon, radius)
        if (webOverpass > 0) {
            return SpeedLimitResult(-1, webOverpass, "web-overpass:${country ?: "unknown"}")
        }

        // 4) WEBVIEW NOMINATIM (country only)
        val webCountry = tryWebNominatim(lat, lon)
        if (webCountry != null) {
            return SpeedLimitResult(-1, -1, "web-nominatim:$webCountry")
        }

        // 5) TOTAL FAILURE → FALLBACK OR NONE
        if (!settings.useCountryFallback()) {
            log("Repo: all methods failed and fallback disabled")
            return SpeedLimitResult(
                speedKmh = -1,
                roadLimitWithoutUnit = -1,
                source = "nofallback"
            )
        }

        log("Repo: all methods failed → applying fallback")

        val fallback = CountrySpeedFallbacks.get(country)
        val chosen = fallback.rural

        return SpeedLimitResult(
            speedKmh = -1,
            roadLimitWithoutUnit = chosen,
            source = "fallback:${country ?: "unknown"}"
        )
    }

    // ---------------------------------------------------------
    // COUNTRY DETECTION (local geocoder)
    // ---------------------------------------------------------
    private fun detectCountry(lat: Double, lon: Double): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val list = geocoder.getFromLocation(lat, lon, 1)
            val code = list?.firstOrNull()?.countryCode
            log("Repo: detected country = $code")
            code
        } catch (e: Exception) {
            log("Repo: geocoder failed: ${e.message}")
            null
        }
    }

    // ---------------------------------------------------------
    // IMPROVED OVERPASS QUERY
    // ---------------------------------------------------------
    private fun buildOverpassQuery(lat: Double, lon: Double, radius: Int): String {
        val q = """
            [out:json][timeout:15];   //was 5 seconds
            way(around:$radius,$lat,$lon)
              ["highway"]
              ["maxspeed"]
              [highway!~"^(cycleway|footway|path|track|service|bridleway|steps|living_street)$"];
            out center;  //was: out tags geom
        """.trimIndent()
        return URLEncoder.encode(q, "UTF-8")
    }

    private fun buildOsmRoadQuery(lat: Double, lon: Double, radius: Int): String {
        val q = """
            [out:json][timeout:15];
            way(around:$radius,$lat,$lon)
              ["highway"]
              [highway!~"^(cycleway|footway|path|track|service|bridleway|steps|living_street)$"];
            out geom;
        """.trimIndent()
        return URLEncoder.encode(q, "UTF-8")
    }

    fun getOsmRoadId(lat: Double, lon: Double, radius: Int): Long? {
        if (!canCallOverpass()) {
            log("Skipping OSM road lookup: Overpass rate limit")
            return null
        }

        val query = buildOsmRoadQuery(lat, lon, radius)
        for (server in overpassServers()) {
            val body = fetchRaw("$server?data=$query") ?: continue
            if (body.contains("429") || body.contains("Too Many Requests", true) ||
                body.contains("error", true)
            ) {
                log("OSM road lookup failed at $server")
                continue
            }

            parseOsmRoadId(body, lat, lon)?.let { wayId ->
                log("OSM road lookup found way=$wayId")
                return wayId
            }
        }
        log("OSM road lookup found no nearby way")
        return null
    }

    private fun parseOsmRoadId(body: String, lat: Double, lon: Double): Long? {
        return try {
            val elements = JSONObject(body).optJSONArray("elements") ?: return null
            var bestWayId: Long? = null
            var bestDistance = 35.0

            for (index in 0 until elements.length()) {
                val element = elements.optJSONObject(index) ?: continue
                if (element.optJSONObject("tags")?.optString("highway").isNullOrBlank()) continue
                val wayId = element.optLong("id", -1L)
                if (wayId <= 0L) continue
                val geometry = element.optJSONArray("geometry") ?: continue
                var wayDistance = Double.MAX_VALUE
                var previousLat: Double? = null
                var previousLon: Double? = null
                for (pointIndex in 0 until geometry.length()) {
                    val point = geometry.optJSONObject(pointIndex) ?: continue
                    val pointLat = point.optDouble("lat", Double.NaN)
                    val pointLon = point.optDouble("lon", Double.NaN)
                    if (!pointLat.isFinite() || !pointLon.isFinite()) continue

                    val priorLat = previousLat
                    val priorLon = previousLon
                    val distance = if (priorLat != null && priorLon != null) {
                        distanceToSegmentMeters(lat, lon, priorLat, priorLon, pointLat, pointLon)
                    } else {
                        haversine(lat, lon, pointLat, pointLon)
                    }
                    wayDistance = minOf(wayDistance, distance)
                    previousLat = pointLat
                    previousLon = pointLon
                }

                if (wayDistance < bestDistance) {
                    bestDistance = wayDistance
                    bestWayId = wayId
                }
            }
            bestWayId
        } catch (e: Exception) {
            log("OSM road lookup parse error: ${e.message}")
            null
        }
    }

    private fun distanceToSegmentMeters(
        lat: Double,
        lon: Double,
        startLat: Double,
        startLon: Double,
        endLat: Double,
        endLon: Double
    ): Double {
        val metersPerDegreeLat = 111_320.0
        val metersPerDegreeLon = metersPerDegreeLat * kotlin.math.cos(Math.toRadians(lat))
        val startX = (startLon - lon) * metersPerDegreeLon
        val startY = (startLat - lat) * metersPerDegreeLat
        val endX = (endLon - lon) * metersPerDegreeLon
        val endY = (endLat - lat) * metersPerDegreeLat
        val segmentX = endX - startX
        val segmentY = endY - startY
        val segmentLengthSquared = segmentX * segmentX + segmentY * segmentY
        val fraction = if (segmentLengthSquared == 0.0) {
            0.0
        } else {
            (-(startX * segmentX + startY * segmentY) / segmentLengthSquared).coerceIn(0.0, 1.0)
        }
        val closestX = startX + fraction * segmentX
        val closestY = startY + fraction * segmentY
        return kotlin.math.sqrt(closestX * closestX + closestY * closestY)
    }

    // ---------------------------------------------------------
    // RAW OVERPASS (multi-server)
    // ---------------------------------------------------------
    private fun tryRawOverpass(lat: Double, lon: Double, radius: Int): Int {
        if (!canCallOverpass()) {
            log("Skipping Overpass: rate limit")
            return -1
        }

        val query = buildOverpassQuery(lat, lon, radius)

        for (server in overpassServers()) {
            val url = "$server?data=$query"
            log("Trying Overpass RAW: $server")

            val start = System.currentTimeMillis()
            val body = fetchRaw(url)
            val duration = System.currentTimeMillis() - start

            if (body == null) {
                log("RAW fetch error from $server after ${duration}ms")
                continue
            }

            if (body.contains("429") || body.contains("Too Many Requests", true)) {
                log("Overpass throttled (429) at $server — switching to next server")
                continue
            }

            if (body.contains("error", true)) {
                log("Overpass returned error JSON at $server: $body")
                continue
            }

            val limit = parseOverpass(body, lat, lon)
            if (limit > 0) {
                log("Overpass success from $server in ${duration}ms → limit=$limit")
                return limit
            } else {
                log("Overpass returned no usable maxspeed from $server (duration ${duration}ms)")
            }
        }

        log("All Overpass servers failed or returned no result")
        return -1
    }


    // ---------------------------------------------------------
    // WEBVIEW OVERPASS (multi-server)
    // ---------------------------------------------------------
    private fun tryWebOverpass(lat: Double, lon: Double, radius: Int): Int {
        val query = buildOverpassQuery(lat, lon, radius)

        for (server in overpassServers()) {
            val url = "$server?data=$query"
            log("Trying Overpass WebView: $server")

            var result: Int? = null
            val latch = Object()

            web.fetch(url) { body ->
                result = if (body != null) parseOverpass(body, lat, lon) else -1
                synchronized(latch) { latch.notify() }
            }

            synchronized(latch) { latch.wait(9000) }

            if (result != null && result!! > 0) return result!!
        }

        return -1
    }

    // ---------------------------------------------------------
    // IMPROVED OVERPASS PARSER (distance-aware)
    // ---------------------------------------------------------
    private fun parseOverpass(body: String, lat: Double, lon: Double): Int {
        return try {
            val root = JSONObject(body)
            val elements = root.optJSONArray("elements") ?: return -1

            var bestSpeed = -1
            var bestDistance = Double.MAX_VALUE

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val tags = el.optJSONObject("tags") ?: continue

                // Extract maxspeed
                val maxspeed = tags.optString("maxspeed", "")
                val speed = maxspeed.filter { it.isDigit() }.toIntOrNull() ?: continue

                // Use center instead of geometry
                val center = el.optJSONObject("center") ?: continue
                val nLat = center.optDouble("lat")
                val nLon = center.optDouble("lon")

                val dist = haversine(lat, lon, nLat, nLon)
                if (dist < bestDistance) {
                    bestDistance = dist
                    bestSpeed = speed
                }
            }

            if (bestDistance > 35) {
                log("Overpass: closest way is too far (${bestDistance}m) → ignoring")
                return -1
            }

            log("Overpass: bestDistance = $bestDistance m, speed = $bestSpeed")
            bestSpeed

        } catch (e: Exception) {
            log("Overpass parse error: ${e.message}")
            -1
        }
    }


    // ---------------------------------------------------------
    // HAVERSINE DISTANCE
    // ---------------------------------------------------------
    private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) *
                Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }

    // ---------------------------------------------------------
    // RAW NOMINATIM
    // ---------------------------------------------------------
    private fun tryRawNominatim(lat: Double, lon: Double): String? {
        log("Nominatim RAW: querying")

        val url =
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$lat&lon=$lon&zoom=10&addressdetails=1"

        val body = fetchRaw(url)
        if (body != null) {
            return parseNominatim(body)
        }

        return null
    }

    private fun parseNominatim(body: String): String? {
        return try {
            val root = JSONObject(body)
            val addr = root.optJSONObject("address") ?: return null
            val code = addr.optString("country_code", "")
            if (code.isNotBlank()) code.lowercase(Locale.US) else null
        } catch (e: Exception) {
            log("Nominatim RAW parse error: ${e.message}")
            null
        }
    }

    // ---------------------------------------------------------
    // WEBVIEW NOMINATIM
    // ---------------------------------------------------------
    private fun tryWebNominatim(lat: Double, lon: Double): String? {
        log("Nominatim WEBVIEW: querying")

        val url =
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$lat&lon=$lon&zoom=10&addressdetails=1"

        var result: String? = null
        val latch = Object()

        web.fetch(url) { body ->
            result = if (body != null) parseNominatim(body) else null
            synchronized(latch) { latch.notify() }
        }

        synchronized(latch) { latch.wait(9000) }
        return result
    }

    // ---------------------------------------------------------
    // RAW HTTP HELPER
    // ---------------------------------------------------------
    private fun fetchRaw(urlString: String): String? {
        return try {
            val url = URL(urlString)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000      // 10 sec connect timeout
                readTimeout = 15000         // 15 sec read timeout
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SpeedAlert/1.0")
                setRequestProperty("Accept-Encoding", "gzip")
            }

            val code = conn.responseCode

            // Log non-200 responses
            if (code != HttpURLConnection.HTTP_OK) {
                log("RAW fetch error: HTTP $code from $urlString")
                return null
            }

            // Handle gzip or normal stream
            val stream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
                java.util.zip.GZIPInputStream(conn.inputStream)
            } else {
                conn.inputStream
            }

            stream.bufferedReader().use { it.readText() }

        } catch (e: java.net.SocketTimeoutException) {
            log("RAW fetch error: timeout")
            null
        } catch (e: Exception) {
            log("RAW fetch error: ${e.message}")
            null
        }
    }


    // ---------------------------------------------------------
    // LOGGING
    // ---------------------------------------------------------
    private val tsFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
    private fun log(msg: String) {
        val ts = LocalDateTime.now().format(tsFormat)
        val msgline = "$ts $msg"

        val intent = Intent("speedalert.debug").apply {
            putExtra("msg", msgline)
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)

        val file = File(context.filesDir, "speedalert.log")
        file.appendText(msgline + "\n")
    }

}
