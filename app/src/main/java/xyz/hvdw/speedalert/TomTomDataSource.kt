package xyz.hvdw.speedalert

import org.json.JSONObject
import org.json.JSONTokener
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class TomTomDataSource(
    private val settings: SettingsManager,
    private val onError: (String) -> Unit
) {
    fun getSpeedLimit(lat: Double, lon: Double, heading: Double? = null): Int? {
        val key = settings.getTomTomApiKey() ?: return null
        val headingParameter = heading
            ?.takeIf { it >= 0 }
            ?.let { "&heading=${it.toInt() % 360}" }
            .orEmpty()
        val url = URL(
            "https://api.tomtom.com/search/2/reverseGeocode/$lat,$lon.json" +
                "?key=${encode(key)}&returnSpeedLimit=true&radius=25$headingParameter"
        )
        val response = request(url, "speed limit") as? JSONObject ?: return null

        val addresses = response.optJSONArray("addresses")
        val address = addresses?.optJSONObject(0)?.optJSONObject("address")
        parseSpeedLimit(address?.opt("speedLimit"))
            ?.let { return it }

        positiveSpeedLimit(response.opt("speedLimit"))
            ?.let { return it }
        positiveSpeedLimit(response.opt("value"))
            ?.let { return it }

        addresses ?: return null
        for (index in 0 until addresses.length()) {
            val addressResult = addresses.optJSONObject(index) ?: continue
            positiveSpeedLimit(addressResult.opt("speedLimit"))
                ?.let { return it }
            positiveSpeedLimit(addressResult.opt("value"))
                ?.let { return it }

            val nestedAddress = addressResult.optJSONObject("address") ?: continue
            positiveSpeedLimit(nestedAddress.opt("speedLimit"))
                ?.let { return it }
            positiveSpeedLimit(nestedAddress.opt("value"))
                ?.let { return it }
        }
        return null
    }

    private fun parseSpeedLimit(value: Any?): Int? {
        val speedLimit = (value as? String)?.trim()?.uppercase() ?: return null
        val match = Regex("^([0-9]+(?:\\.[0-9]+)?)\\s*(KPH|MPH)$").matchEntire(speedLimit)
            ?: return null
        return match.groupValues[1].toDoubleOrNull()
            ?.takeIf { it > 0 }
            ?.let { kotlin.math.round(it).toInt() }
    }

    private fun positiveSpeedLimit(value: Any?): Int? =
        (value as? Number)?.toInt()
            ?.takeIf { it > 0 }
            ?: (value as? String)?.toIntOrNull()?.takeIf { it > 0 }

    fun getNearbyCameras(lat: Double, lon: Double, radiusMeters: Int): List<CameraHit>? {
        val key = settings.getTomTomApiKey() ?: return null
        val url = URL(
            "https://api.tomtom.com/search/2/nearbySearch/.json" +
                "?lat=$lat&lon=$lon&radius=$radiusMeters&categorySet=7373&limit=20&key=${encode(key)}"
        )
        val response = request(url, "speed camera") as? JSONObject ?: return null
        val results = response.optJSONArray("results") ?: return emptyList()

        return buildList {
            for (index in 0 until results.length()) {
                val result = results.optJSONObject(index) ?: continue
                val position = result.optJSONObject("position") ?: continue
                val cameraLat = position.optDouble("lat", Double.NaN)
                val cameraLon = position.optDouble("lon", Double.NaN)
                if (!cameraLat.isFinite() || !cameraLon.isFinite()) continue

                val poi = result.optJSONObject("poi")
                val cameraName = poi?.optString("name").orEmpty()
                    .ifBlank { "Speed camera" }
                val id = result.optString("id").hashCode().toLong().let {
                    if (it == 0L) index.toLong() else it
                }

                add(
                    CameraHit(
                        id = id,
                        lat = cameraLat,
                        lon = cameraLon,
                        type = cameraName,
                        distanceMeters = distanceMeters(lat, lon, cameraLat, cameraLon)
                    )
                )
            }
        }.sortedBy { it.distanceMeters }
    }

    private fun request(
        url: URL,
        description: String,
        onNotFound: (() -> Unit)? = null
    ): Any? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 10000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "SpeedAlert/1.0")
            }

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                val errorBody = connection.errorStream?.bufferedReader()?.use { reader ->
                    val buffer = CharArray(512)
                    val length = reader.read(buffer)
                    if (length > 0) String(buffer, 0, length) else ""
                }.orEmpty().replace(Regex("\\s+"), " ").trim()
                val detail = errorBody.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()
                onError("TomTom $description request failed: HTTP $responseCode$detail")
                if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) onNotFound?.invoke()
                return null
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            JSONTokener(body).nextValue()
        } catch (e: Exception) {
            onError("TomTom $description request failed: ${e.message}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())

    private fun distanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 6371000.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
