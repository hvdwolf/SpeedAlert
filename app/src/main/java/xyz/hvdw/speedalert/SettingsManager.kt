package xyz.hvdw.speedalert

import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import kotlin.math.roundToInt

class SettingsManager(context: Context) {

    private val prefs = context.getSharedPreferences("speedalert_settings", Context.MODE_PRIVATE)

    // ---------------------------------------------------------
    // SPEEDOMETER OVERLAY
    // ---------------------------------------------------------
    fun getShowSpeedometer(): Boolean =
        prefs.getBoolean("show_speedometer", true)

    fun setShowSpeedometer(v: Boolean) {
        prefs.edit().putBoolean("show_speedometer", v).apply()
    }

    fun useSignOverlay(): Boolean {
        return prefs.getBoolean("use_sign_overlay", false)
    }

    fun setUseSignOverlay(value: Boolean) {
        prefs.edit().putBoolean("use_sign_overlay", value).apply()
    }

    fun useVerticalSignOverlay(): Boolean =
        prefs.getBoolean("use_vertical_sign_overlay", false)

    fun setUseVerticalSignOverlay(value: Boolean) {
        prefs.edit().putBoolean("use_vertical_sign_overlay", value).apply()
    }

    fun hideCurrentSpeed(): Boolean {
        return prefs.getBoolean("hide_current_speed", false)
    }

    fun setHideCurrentSpeed(value: Boolean) {
        prefs.edit().putBoolean("hide_current_speed", value).apply()
    }

    fun setMinimizeOnStart(value: Boolean) {
        prefs.edit().putBoolean("minimize_on_start", value).apply()
    }

    fun getMinimizeOnStart(): Boolean {
        return prefs.getBoolean("minimize_on_start", false)
    }

    fun getInt(key: String, default: Int): Int {
        return prefs.getInt(key, default)
    }

    fun set(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun showUnits(): Boolean =
        prefs.getBoolean("show_units", false)

    fun setShowUnits(value: Boolean) {
        prefs.edit().putBoolean("show_units", value).apply()
    }

    // ---------------------------------------------------------
    // OVERSPEED MODE
    // ---------------------------------------------------------
    fun isOverspeedModePercentage(): Boolean =
        prefs.getBoolean("overspeed_mode_percentage", true)

    fun setOverspeedModePercentage(v: Boolean) {
        prefs.edit().putBoolean("overspeed_mode_percentage", v).apply()
    }

    // ---------------------------------------------------------
    // OVERSPEED VALUES
    // ---------------------------------------------------------
    fun getOverspeedPercentage(): Int =
        prefs.getInt("overspeed_pct", 10)

    fun setOverspeedPercentage(v: Int) {
        prefs.edit().putInt("overspeed_pct", v).apply()
    }

    fun getOverspeedFixedKmh(): Int =
        prefs.getInt("overspeed_fixed_kmh", 5)

    fun setOverspeedFixedKmh(v: Int) {
        prefs.edit().putInt("overspeed_fixed_kmh", v).apply()
    }

    // ---------------------------------------------------------
    // Does the user want country fallback speeds?
    // ---------------------------------------------------------
    fun useCountryFallback(): Boolean {
        return prefs.getBoolean("swuse_country_fallback", true)
    }

    fun setUseCountryFallback(value: Boolean) {
        prefs.edit().putBoolean("swuse_country_fallback", value).apply()
    }


    // ---------------------------------------------------------
    // BROADCAST
    // ---------------------------------------------------------
    fun isBroadcastEnabled(): Boolean =
        prefs.getBoolean("broadcast_enabled", true)

    fun setBroadcastEnabled(v: Boolean) {
        prefs.edit().putBoolean("broadcast_enabled", v).apply()
    }

    // ---------------------------------------------------------
    // KMH / MPH (USER CONTROLLED)
    // ---------------------------------------------------------
    fun usesMph(): Boolean =
        prefs.getBoolean("use_mph", false)

    fun setUseMph(value: Boolean) {
        prefs.edit().putBoolean("use_mph", value).apply()
    }

    fun shouldConvertToMph(): Boolean =
        !countryUsesMph() && usesMph()

    fun shouldConvertToKmh(): Boolean =
        countryUsesMph() && !usesMph()

    fun displayUnit(): String {
        return if (usesMph()) "mph" else "km/h"
    }

    fun convertSpeed(value: Int): Int {
        return when {
            shouldConvertToMph() -> (value * 0.621371).roundToInt()
            shouldConvertToKmh() -> (value / 0.621371).roundToInt()
            else -> value
        }
    }

    // ---------------------------------------------------------
    // SOUND VOLUME
    // ---------------------------------------------------------
    fun getBeepVolume(): Float =
        prefs.getFloat("beep_volume", 1.0f)

    fun setBeepVolume(v: Float) {
        prefs.edit().putFloat("beep_volume", v).apply()
    }

    fun showSpeakerMuteButton(): Boolean =
        prefs.getBoolean("show_mute_button", true)

    fun setShowSpeakerMuteButton(value: Boolean) {
        prefs.edit().putBoolean("show_mute_button", value).apply()
    }

    fun setBeepOnce(value: Boolean) {
        prefs.edit().putBoolean("beep_once", value).apply()
    }

    fun beepOnce(): Boolean {
        return prefs.getBoolean("beep_once", false)
    }

    fun setSpeakOnce(value: Boolean) {
        prefs.edit().putBoolean("speak_once", value).apply()
    }

    fun speakOnce(): Boolean {
        return prefs.getBoolean("speak_once", false)
    }

    // ---------------------------------------------------------
    // CUSTOM SOUND
    // ---------------------------------------------------------
    fun getCustomSound(): Uri? {
        val s = prefs.getString("custom_sound", null) ?: return null
        return Uri.parse(s)
    }

    fun setCustomSound(uri: Uri?) {
        prefs.edit().putString("custom_sound", uri?.toString()).apply()
    }

    // ---------------------------------------------------------
    // AUDIO OUTPUT STREAM
    // ---------------------------------------------------------
    fun setAudioStream(value: String) {
        prefs.edit().putString("audio_stream", value).apply()
    }

    fun getAudioStream(): String {
        return prefs.getString("audio_stream", "media") ?: "media"
    }

    fun getAudioAttributes(): AudioAttributes {
        return when (getAudioStream()) {

            "media" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            "notification" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            "alarm" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            "ring" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            "system" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            "navigation" -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            else -> AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        }
    }

    fun setSpeakTtsSpeedcamWarning(enabled: Boolean) {
        prefs.edit().putBoolean("speak_tts_speedcam_warning", enabled).apply()
    }

    fun getSpeakTtsSpeedcamWarning(): Boolean {
        return prefs.getBoolean("speak_tts_speedcam_warning", true)
    }


    // ---------------------------------------------------------
    // OVERLAY POSITION
    // ---------------------------------------------------------
    fun getOverlayX(): Int =
        prefs.getInt("overlay_x", 50)

    fun getOverlayY(): Int =
        prefs.getInt("overlay_y", 50)

    fun setOverlayX(x: Int) {
        prefs.edit().putInt("overlay_x", x).apply()
    }

    fun setOverlayY(y: Int) {
        prefs.edit().putInt("overlay_y", y).apply()
    }

    // ---------------------------------------------------------
    // WHEN OVERLAY TAPPED, MUTE/UNMUTE
    // ---------------------------------------------------------
    fun isMuted(): Boolean =
        prefs.getBoolean("mute_beep", false)

    fun setMuted(value: Boolean) {
        prefs.edit().putBoolean("mute_beep", value).apply()
    }


    // ---------------------------------------------------------
    // COUNTRY IDENTIFICATION (STILL STORED, NOT USED FOR MPH)
    // ---------------------------------------------------------
    private val KEY_COUNTRY_CODE = "country_code"

    fun setCountryCode(code: String) {
        prefs.edit().putString(KEY_COUNTRY_CODE, code).apply()
    }

    fun getCountryCode(): String? =
        prefs.getString(KEY_COUNTRY_CODE, null)

    private val mphCountries = setOf(
        "US", // United States
        "GB", // United Kingdom
        "LR", // Liberia
        "MM", // Myanmar
        "BS", // Bahamas
        "BZ", // Belize
        "KY"  // Cayman Islands
    )

    // ---------------------------------------------------------
    // COUNTRY Database IDENTIFICATION (IF USED)
    // ---------------------------------------------------------
    fun countryUsesMph(): Boolean {
        val code = getCountryCode()?.uppercase() ?: return false
        return mphCountries.contains(code)
    }

    fun setSpeedLimitDbName(name: String) {
        prefs.edit().putString("speed_limit_db_name", name).apply()
    }

    fun getSpeedLimitDbName(): String? {
        return prefs.getString("speed_limit_db_name", null)
    }

    fun setCameraDbName(name: String) {
        prefs.edit().putString("camera_db_name", name).apply()
    }

    fun getCameraDbName(): String? {
        return prefs.getString("camera_db_name", null)
    }

    fun getTomTomApiKey(): String? =
        prefs.getString("tomtom_api_key", null)?.takeIf { it.isNotBlank() }

    fun setTomTomApiKey(value: String) {
        prefs.edit().putString("tomtom_api_key", value.trim().ifEmpty { null }).apply()
    }



    // ---------------------------------------------------------
    // Get/set speed limit retrieval thresholds
    // ---------------------------------------------------------
    fun getSpeedLimitFetchIntervalMs(): Long {
        return prefs.getLong("speed_limit_fetch_interval", 4000L)
    }

    fun setSpeedLimitFetchIntervalMs(value: Long) {
        prefs.edit().putLong("speed_limit_fetch_interval", value).apply()
    }

    fun getMinDistanceForFetch(): Float {
        return prefs.getFloat("min_distance_fetch", 10f)
    }

    fun setMinDistanceForFetch(value: Float) {
        prefs.edit().putFloat("min_distance_fetch", value).apply()
    }


    fun setOverlayAlpha(value: Int) {
        prefs.edit().putInt("overlay_alpha", value).apply()
    }


    fun setBrightness(value: Int) {
        prefs.edit().putInt("speedo_brightness", value).apply()
    }


    fun setOverlayTextScale(value: Float) {
        prefs.edit().putFloat("overlay_text_scale", value).apply()
    }

    // ---------------------------------------------------------
    // Get/set settings for Autostarting the GPS recording
    // ---------------------------------------------------------
    fun getAutoStartGpsRecording(): Boolean =
    prefs.getBoolean("auto_start_gps_recording", false)

    fun setAutoStartGpsRecording(enabled: Boolean) {
        prefs.edit().putBoolean("auto_start_gps_recording", enabled).apply()
    }

    fun getGPSIntervalMs(): Long {
        return prefs.getLong("gps_interval", 2000L)
    }

    fun setGPSIntervalMs(value: Long) {
        prefs.edit().putLong("gps_interval", value).apply()
    }

}
