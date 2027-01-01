package xyz.hvdw.speedalert

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Menu
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL
import java.net.HttpURLConnection
import org.json.JSONObject
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt



class MainActivity : AppCompatActivity() {

    private lateinit var txtSpeed: TextView
    private lateinit var txtLimit: TextView
    private lateinit var txtStatus: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnStartGpsRecording: Button
    private lateinit var btnStopGpsRecording: Button
    private lateinit var txtGpsRecordingStatus: TextView
    private lateinit var txtGpsRecordingPoints: TextView
    //private lateinit var btnSettings: Button
    //private lateinit var btnDebug: Button
    //private lateinit var btnAbout: Button
    private lateinit var btnManageGpx: Button
    //private lateinit var btnCheckUpdates: Button
    private lateinit var btnMore: ImageButton


    private lateinit var settings: SettingsManager
    private var defaultTextColor: Int = 0
    private var pendingUpdateVersion: String? = null
    private var awaitingInstallSourcePermission = false
    private var autoStartServiceStarted = false

    private val LOCATION_REQUEST = 1001
    private val BACKGROUND_LOCATION_REQUEST = 1002
    private val NOTIFICATION_REQUEST = 2001

    private var gpsRecordingReceiverRegistered = false

    private val updateCheckHandler = Handler(Looper.getMainLooper())
    private val periodicUpdateCheck = object : Runnable {
        override fun run() {
            if (isFinishing || isDestroyed) return

            checkForNewVersion()
            checkForDatabaseUpdates()
            updateCheckHandler.postDelayed(this, UPDATE_CHECK_INTERVAL_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pendingUpdateVersion = savedInstanceState?.getString(STATE_PENDING_UPDATE_VERSION)
        awaitingInstallSourcePermission =
            savedInstanceState?.getBoolean(STATE_AWAITING_INSTALL_SOURCE_PERMISSION) ?: false

        settings = SettingsManager(this)

        // ---------------------------------------------------------
        // UI ELEMENTS
        // ---------------------------------------------------------
        txtSpeed = findViewById(R.id.txtSpeed)
        txtLimit = findViewById(R.id.txtLimit)
        txtStatus = findViewById(R.id.txtStatus)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        //btnSettings = findViewById(R.id.btnSettings)
        //btnDebug = findViewById(R.id.btnDebugScreen)
        //btnAbout = findViewById(R.id.btnAbout)
        //btnAbout.bringToFront()
        btnStartGpsRecording = findViewById(R.id.btnStartGpsRecording)
        btnStopGpsRecording = findViewById(R.id.btnStopGpsRecording)
        txtGpsRecordingStatus = findViewById(R.id.txtGpsRecordingStatus)
        txtGpsRecordingPoints = findViewById(R.id.txtGpsRecordingPoints)
        btnManageGpx = findViewById(R.id.btnManageGpx)
        //btnCheckUpdates = findViewById(R.id.btnCheckUpdates)
        btnMore = findViewById(R.id.btnMore)
        btnMore.bringToFront()


        defaultTextColor = txtSpeed.currentTextColor

        // ---------------------------------------------------------
        // BUTTONS
        // ---------------------------------------------------------
        btnStart.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(Intent(this, DrivingService::class.java))
            } else {
                startService(Intent(this, DrivingService::class.java))
            }
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, DrivingService::class.java))
        }


        btnStartGpsRecording.setOnClickListener {
            val intent = Intent(this, DrivingService::class.java).apply {
                action = DrivingService.ACTION_START_GPS_RECORDING
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }

        btnStopGpsRecording.setOnClickListener {
            val intent = Intent(this, DrivingService::class.java).apply {
                action = DrivingService.ACTION_STOP_GPS_RECORDING
            }
            startService(intent)
        }

        btnManageGpx.setOnClickListener {
            openGpxFiles()
        }


        btnMore.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menuInflater.inflate(R.menu.menu_more, menu)
                val documentMenuItems = populateDocumentMenu(menu)
                setOnMenuItemClickListener { item ->
                    val document = documentMenuItems[item.itemId]
                    if (document != null) {
                        openDocument(document)
                        true
                    } else when (item.itemId) {
                        R.id.menu_settings -> {
                            startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                            true
                        }
                        R.id.menu_debug -> {
                            startActivity(Intent(this@MainActivity, DebugActivity::class.java))
                            true
                        }
                        R.id.menu_check_updates -> {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.checking_for_updates),
                                           Toast.LENGTH_SHORT
                            ).show()
                            checkForNewVersion(manual = true)
                            checkForDatabaseUpdates(manual = true)
                            true
                        }
                        R.id.menu_display_changelog -> {
                            openChangelog()
                            true
                        }
                        R.id.menu_about -> {
                            showAboutDialog()
                            true
                        }
                        else -> false
                    }
                }
                show()
            }
        }


        // ---------------------------------------------------------
        // PERMISSIONS
        // ---------------------------------------------------------
        requestNotificationPermission()
        checkLocationPermission()
        checkBackgroundLocationPermission()
        requestBatteryOptimizationExemption()

        registerReceiver(speedReceiver, IntentFilter("xyz.hvdw.speedalert.SPEED_UPDATE"))

        val gpsRecordingFilter = IntentFilter(
            DrivingService.ACTION_GPS_RECORDING_STATUS
        )

        ContextCompat.registerReceiver(
            this,
            gpsRecordingReceiver,
            gpsRecordingFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        gpsRecordingReceiverRegistered = true

        // Check for new app version
        checkForNewVersion()

        // Check for new database versions
        checkForDatabaseUpdates()

        updateCheckHandler.postDelayed(periodicUpdateCheck, UPDATE_CHECK_INTERVAL_MS)

        // ---------------------------------------------------------
        // AUTO-START + MINIMIZE
        // ---------------------------------------------------------
        maybeAutoStartService()
    // End of onCreate()
    }

    // ---------------------------------------------------------
    // GPX functionality
    // ---------------------------------------------------------
    private val gpsRecordingReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != DrivingService.ACTION_GPS_RECORDING_STATUS) return

                val recording = intent.getBooleanExtra(
                    DrivingService.EXTRA_GPS_RECORDING, false
                )

                val fileName = intent.getStringExtra(
                    DrivingService.EXTRA_GPS_RECORDING_FILE
                )

                val points = intent.getIntExtra(
                    DrivingService.EXTRA_GPS_RECORDING_POINTS, 0
                )

                runOnUiThread {
                    updateGpsRecordingUi(recording, fileName, points)
                }
        }
    }

    private fun updateGpsRecordingUi(
        recording: Boolean,
        fileName: String? = null,
        points: Int = 0
    ) {
        btnStartGpsRecording.isEnabled = !recording
        btnStopGpsRecording.isEnabled = recording

        txtGpsRecordingStatus.text = if (recording) {
            if (fileName != null) {
                "${getString(R.string.gps_recording_active)}: $fileName"
            } else {
                getString(R.string.gps_recording_active)
            }
        } else {
            getString(R.string.gps_recording_stopped)
        }

        txtGpsRecordingPoints.text = if (recording) {
            getString(R.string.gps_recording_points, points)
        } else {
            getString(R.string.gps_recording_points_saved, points)
        }
    }


    override fun onResume() {
        super.onResume()

        // Overlay permission check only — NO auto-start here
        if (!Settings.canDrawOverlays(this)) {
            txtStatus.text = getString(R.string.overlay_permission_missing)
            requestOverlayPermission()
        }

        restoreGpsRecordingStatus()
        if (awaitingInstallSourcePermission) {
            awaitingInstallSourcePermission = false
            val version = pendingUpdateVersion
            pendingUpdateVersion = null
            if (version != null && packageManager.canRequestPackageInstalls()) {
                downloadAndInstallUpdate(version)
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.update_install_permission_denied),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        cleanupCompletedUpdateInstall()
        maybeShowChangelogPrompt()
        maybeAutoStartService()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_PENDING_UPDATE_VERSION, pendingUpdateVersion)
        outState.putBoolean(
            STATE_AWAITING_INSTALL_SOURCE_PERMISSION,
            awaitingInstallSourcePermission
        )
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        updateCheckHandler.removeCallbacks(periodicUpdateCheck)
        super.onDestroy()
        if (gpsRecordingReceiverRegistered) {
            unregisterReceiver(gpsRecordingReceiver)
            gpsRecordingReceiverRegistered = false
        }
        unregisterReceiver(speedReceiver)
    }

    // ---------------------------------------------------------
    // AUTO-START + MINIMIZE LOGIC
    // ---------------------------------------------------------
    private fun maybeAutoStartService() {
        if (autoStartServiceStarted) return

        val prefs = getSharedPreferences("speedalert_prefs", MODE_PRIVATE)
        val autoStart = prefs.getBoolean("auto_start_service", false)

        val minimize = settings.getMinimizeOnStart()

        if (!autoStart) return

        // A location foreground service can start from the visible activity with foreground location access.
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) return

        // request external storage for non head unit devices
        if (checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),
                3001
            )
        }


        // Start the service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this, DrivingService::class.java))
        } else {
            startService(Intent(this, DrivingService::class.java))
        }
        autoStartServiceStarted = true

        // Minimize if user enabled it
        if (minimize) {
            moveTaskToBack(true)
        }
    }

    // ---------------------------------------------------------
    // ABOUT DIALOG
    // ---------------------------------------------------------
    private fun showAboutDialog() {
        val version = BuildConfig.VERSION_NAME
        val author = "Harry van der Wolf (Surfer63)"
        val description = getString(R.string.about_description)
        val disclaimer_header = getString(R.string.disclaimer_header)
        val disclaimer = getString(R.string.disclaimer_body)

        val message =
            "SpeedAlert v$version\n" +
            "$author\n\n" +
            "$description\n\n" +
            "$disclaimer_header\n" +
            "$disclaimer"


        AlertDialog.Builder(this)
            .setTitle(getString(R.string.about_title))
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    @Suppress("DEPRECATION")
    private fun maybeShowChangelogPrompt() {
        val lastUpdateTime = packageManager.getPackageInfo(packageName, 0).lastUpdateTime
        val preferences = getSharedPreferences(CHANGELOG_PREFS, MODE_PRIVATE)
        if (preferences.getLong(KEY_LAST_CHANGELOG_PROMPT_UPDATE, 0L) == lastUpdateTime) {
            return
        }

        preferences.edit().putLong(KEY_LAST_CHANGELOG_PROMPT_UPDATE, lastUpdateTime).apply()
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.changelog_prompt_title))
            .setMessage(getString(R.string.changelog_prompt_message))
            .setPositiveButton(getString(R.string.changelog_prompt_yes)) { _, _ ->
                openChangelog()
            }
            .setNegativeButton(getString(R.string.changelog_prompt_no), null)
            .show()
    }

    private fun openChangelog() {
        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://github.com/hvdwolf/SpeedAlert/blob/main/Changelog.md")
            )
        )
    }

    private fun openDocument(filename: String) {
        startActivity(Intent(this, DocumentActivity::class.java).putExtra(
            DocumentActivity.EXTRA_DOCUMENT, filename
        ))
    }

    private fun populateDocumentMenu(menu: Menu): Map<Int, String> {
        val submenu = menu.findItem(R.id.menu_documents).subMenu
            ?: throw IllegalStateException("Documents menu is missing its submenu")
        submenu.clear()

        val documentTitles = mapOf(
            "Add_or_Modify_road_speedlimits_in_OpenStreetMap.md" to R.string.menu_edit_osm_speed_limits,
            "autostart_speedalert.md" to R.string.menu_doc_autostart,
            "BoundingBoxes_vs_Polylines.md" to R.string.menu_database_working_explained,
            "countries_iso.md" to R.string.menu_doc_countries_iso,
            "Country_Statistics.md" to R.string.menu_doc_country_statistics,
            "LocalDatabases.md" to R.string.menu_doc_local_databases,
            "Settings_Explained.md" to R.string.menu_doc_settings_explained,
            "Used_Licenses.md" to R.string.menu_doc_used_licenses,
            "Use_tomtom_key.md" to R.string.menu_doc_tomtom_key
        )

        val filenames = try {
            assets.list(DocumentActivity.DOCUMENTS_ASSET_DIRECTORY)
                ?.filter { it.endsWith(".md", ignoreCase = true) }
                ?.sortedBy { it.lowercase() }
                ?: throw IOException("Could not list bundled documents")
        } catch (e: IOException) {
            Toast.makeText(this, "Unable to load documents: ${e.message}", Toast.LENGTH_LONG).show()
            return emptyMap()
        }

        return filenames.mapIndexed { index, filename ->
            val itemId = DOCUMENT_MENU_ITEM_ID_BASE + index
            val titleRes = documentTitles[filename]
            val title = if (titleRes != null) {
                getString(titleRes)
            } else {
                filename.removeSuffix(".md")
                    .replace('_', ' ')
                    .replaceFirstChar { it.uppercase() }
            }
            submenu.add(Menu.NONE, itemId, index, title)
            itemId to filename
        }.toMap()
    }


    // ---------------------------------------------------------
    // SPEED RECEIVER
    // ---------------------------------------------------------
    private val speedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {

            val rawSpeed = intent?.getIntExtra("speed", -1) ?: -1
            val rawLimit = intent?.getIntExtra("limit", -1) ?: -1
            val overspeed = intent?.getBooleanExtra("overspeed", false) ?: false
            val acc = intent?.getFloatExtra("accuracy", -1f) ?: -1f

            val unit = settings.displayUnit()

            txtSpeed.text = if (rawSpeed >= 0)
                "${settings.convertSpeed(rawSpeed)} $unit"
            else "--"

            txtLimit.text = if (rawLimit > 0)
                "${settings.convertSpeed(rawLimit)} $unit"
            else "--"

            txtStatus.text = if (acc >= 0)
                //getString(R.string.gps_accuracy, acc.roundToInt())
                getString(R.string.gps_accuracy, acc)
            else getString(R.string.gps_waiting)

            if (overspeed) {
                txtSpeed.setTextColor(Color.RED)
                txtLimit.setTextColor(Color.RED)
            } else {
                txtSpeed.setTextColor(defaultTextColor)
                txtLimit.setTextColor(defaultTextColor)
            }
        }
    }

    // ---------------------------------------------------------
    // PERMISSIONS
    // ---------------------------------------------------------
    private fun checkLocationPermission() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_REQUEST
            )
        }
    }

    private fun checkBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (checkSelfPermission(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    arrayOf(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                    BACKGROUND_LOCATION_REQUEST
                )
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_REQUEST
                )
            }
        }
    }

    // ---------------------------------------------------------
    // BATTERY OPTIMIZATION EXEMPTION
    // ---------------------------------------------------------
    private fun requestBatteryOptimizationExemption() {
        val pm = getSystemService(PowerManager::class.java)

        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                try {
                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    startActivity(intent)
                } catch (e2: Exception) {
                    Toast.makeText(
                        this,
                        "Please disable battery optimization manually",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // ---------------------------------------------------------
    // OVERLAY PERMISSION
    // ---------------------------------------------------------
    private fun requestOverlayPermission() {
        if (Settings.canDrawOverlays(this)) return

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_overlay_title))
            .setMessage(getString(R.string.dialog_overlay_message))
            .setPositiveButton(getString(R.string.dialog_grant)) { _, _ -> openOverlaySettings() }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    private fun openOverlaySettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (e: Exception) {
            showFytOverlayHelp()
        }
    }

    private fun showFytOverlayHelp() {
        AlertDialog.Builder(this)
            .setTitle("Overlay Permission (FYT)")
            .setMessage(
                "Your FYT head unit hides the overlay permission screen.\n\n" +
                        "To enable overlays:\n" +
                        "1. Go to Factory Settings\n" +
                        "2. Enter password: 3368 or 8888\n" +
                        "3. Find 'App permissions' or 'Overlay apps'\n" +
                        "4. Enable overlay for SpeedAlert\n\n" +
                        "If overlays still fail, reboot the unit."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun checkForNewVersion(manual: Boolean = false) {
        Thread {
            try {
                val url = URL("https://api.github.com/repos/hvdwolf/SpeedAlert/releases/latest")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.setRequestProperty("User-Agent", "SpeedAlert")

                val json = conn.inputStream.bufferedReader().readText()
                val obj = JSONObject(json)

                if (!obj.has("tag_name")) {
                    Log.e("UpdateCheck", "GitHub response missing tag_name: $json")
                    return@Thread
                }

                val latestTag = obj.getString("tag_name").trim()
                val latestClean = latestTag.removePrefix("v").removePrefix("V")

                val currentVersion = BuildConfig.VERSION_NAME.trim()

                if (isNewerVersion(latestClean, currentVersion)) {
                    runOnUiThread { showUpdateDialog(latestClean) }
                } else if (manual) {
                    runOnUiThread {
                        Toast.makeText(this, getString(R.string.app_up_to_date), Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                Log.e("UpdateCheck", "Failed to check update", e)
                if (manual) {
                    runOnUiThread {
                        Toast.makeText(this, getString(R.string.update_check_failed), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }.start()
    }


    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".")
        val currentParts = current.split(".")

        val maxLen = maxOf(latestParts.size, currentParts.size)

        for (i in 0 until maxLen) {
            val l = latestParts.getOrNull(i)?.toIntOrNull() ?: 0
            val c = currentParts.getOrNull(i)?.toIntOrNull() ?: 0

            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun checkForDatabaseUpdates(manual: Boolean = false) {
        lifecycleScope.launch {
            val databases = mutableListOf<CountryDatabase>()

            val allIsoCodes = eu_iso_codes +
            asia_iso_codes +
            americas_iso_codes +
            africa_iso_codes +
            australia_oceania_iso_codes

            // Speed-limit databases
            for (iso in allIsoCodes) {
                val file = File("/storage/emulated/0/Android/media/xyz.hvdw.speedalert/$iso.sqlite")
                if (file.exists()) {
                    databases.add(CountryDatabase(iso, file))
                }
            }

            // Camera databases
            for (iso in allIsoCodes) {
                val file = File("/storage/emulated/0/Android/media/xyz.hvdw.speedalert/$iso-camera.sqlite")
                if (file.exists()) {
                    databases.add(CountryDatabase(iso, file))
                }
            }

            val result = checkDatabaseUpdates(databases)

            if (result.errors.isNotEmpty()) {
                Log.e("DbUpdate", result.errors.joinToString("\n"))
                if (manual) {
                    Toast.makeText(
                        this@MainActivity,
                        result.errors.joinToString("\n"),
                                   Toast.LENGTH_LONG
                    ).show()
                }
            }

            if (result.updates.isNotEmpty()) {
                showDatabaseUpdatesDialog(result.updates)
            } else if (manual) {
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.databases_up_to_date),
                               Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDatabaseUpdatesDialog(updates: List<DatabaseUpdate>) {
        val databases = updates
            .map { it.databaseFile.name.removeSuffix(".sqlite").uppercase() }
            .distinct()
            .sorted()
            .joinToString(", ")

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.database_update_dialog_title))
            .setMessage(getString(R.string.database_update_dialog_message, databases))
            .setPositiveButton(getString(R.string.database_update_install)) { _, _ ->
                installDatabaseUpdates(updates)
            }
            .setNegativeButton(getString(R.string.database_update_cancel), null)
            .show()
    }

    private fun installDatabaseUpdates(updates: List<DatabaseUpdate>) {
        val progressDialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.database_update_downloading))
            .setView(ProgressBar(this).apply { isIndeterminate = true })
            .setCancelable(false)
            .show()

        lifecycleScope.launch {
            val result = downloadAndInstallDatabaseUpdates(updates, cacheDir)
            progressDialog.dismiss()

            if (result.errors.isNotEmpty()) {
                Log.e("DbUpdate", result.errors.joinToString("\n"))
                Toast.makeText(
                    this@MainActivity,
                    getString(
                        R.string.database_update_install_failed,
                        result.installed.size,
                        result.errors.joinToString("\n")
                    ),
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.database_update_installed, result.installed.size),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showUpdateDialog(latest: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.update_available_title))
            .setMessage(getString(R.string.update_available_message, latest))
            .setPositiveButton(getString(R.string.update_available_open)) { _, _ ->
                beginAppUpdate(latest)
            }
            .setNegativeButton(getString(R.string.update_available_cancel), null)
            .show()
    }

    private fun beginAppUpdate(version: String) {
        if (packageManager.canRequestPackageInstalls()) {
            downloadAndInstallUpdate(version)
            return
        }

        pendingUpdateVersion = version
        awaitingInstallSourcePermission = true
        try {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName")
                )
            )
        } catch (e: Exception) {
            awaitingInstallSourcePermission = false
            pendingUpdateVersion = null
            Log.e("AppUpdate", "Could not open install-source settings", e)
            Toast.makeText(
                this,
                getString(R.string.update_install_permission_denied),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun downloadAndInstallUpdate(version: String) {
        val progressDialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.update_downloading))
            .setView(ProgressBar(this).apply { isIndeterminate = true })
            .setCancelable(false)
            .show()

        lifecycleScope.launch {
            var apk: File? = null
            try {
                apk = withContext(Dispatchers.IO) { downloadUpdateApk(version) }
                progressDialog.dismiss()
                openAppInstaller(apk)
            } catch (e: kotlinx.coroutines.CancellationException) {
                progressDialog.dismiss()
                apk?.delete()
                throw e
            } catch (e: Exception) {
                progressDialog.dismiss()
                apk?.delete()
                Log.e("AppUpdate", "Could not download or open app update", e)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.update_download_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun downloadUpdateApk(expectedVersion: String): File {
        val metadataConnection = URL(
            "https://api.github.com/repos/hvdwolf/SpeedAlert/releases/latest"
        ).openConnection() as HttpURLConnection
        metadataConnection.connectTimeout = 10_000
        metadataConnection.readTimeout = 10_000
        metadataConnection.setRequestProperty("User-Agent", "SpeedAlert")

        val release = try {
            val json = metadataConnection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(json)
        } finally {
            metadataConnection.disconnect()
        }

        val releaseVersion = release.optString("tag_name")
            .trim()
            .removePrefix("v")
            .removePrefix("V")
        if (releaseVersion != expectedVersion) {
            throw IOException("The latest release changed while preparing the update")
        }

        val assets = release.optJSONArray("assets")
            ?: throw IOException("The latest release has no assets")
        var apkAsset: JSONObject? = null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            if (asset.optString("name") == "xyz.hvdw.speedalert.apk") {
                apkAsset = asset
                break
            }
        }
        val asset = apkAsset ?: throw IOException("The latest release APK was not found")
        val downloadUrl = URL(asset.getString("browser_download_url"))
        if (downloadUrl.protocol != "https" || downloadUrl.host != "github.com") {
            throw IOException("The release APK URL is not trusted")
        }

        val expectedSize = asset.optLong("size", -1)
        if (expectedSize <= 0 || expectedSize > MAX_UPDATE_APK_SIZE) {
            throw IOException("The release APK has an invalid size")
        }

        val updateDirectory = File(cacheDir, "updates")
        if (!updateDirectory.isDirectory && !updateDirectory.mkdirs()) {
            throw IOException("Could not create update cache")
        }
        val temporaryApk = File(updateDirectory, "speedalert-update.apk.tmp")
        val downloadedApk = File(updateDirectory, "speedalert-update.apk")

        try {
            val connection = downloadUrl.openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "SpeedAlert")
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("GitHub returned HTTP ${connection.responseCode}")
                }
                connection.inputStream.use { input ->
                    FileOutputStream(temporaryApk).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var totalBytes = 0L
                        while (true) {
                            val bytesRead = input.read(buffer)
                            if (bytesRead < 0) break
                            totalBytes += bytesRead
                            if (totalBytes > expectedSize) {
                                throw IOException("The downloaded APK is larger than expected")
                            }
                            output.write(buffer, 0, bytesRead)
                        }
                        if (totalBytes != expectedSize) {
                            throw IOException("The downloaded APK size does not match the release")
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }

            val packageInfo = packageManager.getPackageArchiveInfo(temporaryApk.absolutePath, 0)
                ?: throw IOException("The downloaded file is not a valid APK")
            @Suppress("DEPRECATION")
            val apkVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                packageInfo.versionCode.toLong()
            }
            if (packageInfo.packageName != packageName ||
                packageInfo.versionName?.removePrefix("v")?.removePrefix("V") != expectedVersion ||
                apkVersionCode < BuildConfig.VERSION_CODE.toLong()
            ) {
                throw IOException("The downloaded APK is not a newer SpeedAlert version")
            }

            if (downloadedApk.exists() && !downloadedApk.delete()) {
                throw IOException("Could not replace the cached update")
            }
            if (!temporaryApk.renameTo(downloadedApk)) {
                throw IOException("Could not prepare the downloaded update")
            }
            return downloadedApk
        } catch (e: Exception) {
            temporaryApk.delete()
            downloadedApk.delete()
            throw e
        }
    }

    private fun openAppInstaller(apk: File) {
        val apkUri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            apk
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (installIntent.resolveActivity(packageManager) == null) {
            throw IOException("No package installer is available")
        }

        getSharedPreferences(APP_UPDATE_PREFS, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_UPDATE_INSTALL_STARTED, true)
            .apply()
        try {
            startActivity(installIntent)
        } catch (e: Exception) {
            getSharedPreferences(APP_UPDATE_PREFS, MODE_PRIVATE)
                .edit()
                .remove(KEY_UPDATE_INSTALL_STARTED)
                .apply()
            throw e
        }
    }

    private fun cleanupCompletedUpdateInstall() {
        val preferences = getSharedPreferences(APP_UPDATE_PREFS, MODE_PRIVATE)
        if (!preferences.getBoolean(KEY_UPDATE_INSTALL_STARTED, false)) return

        val downloadedApk = File(cacheDir, "updates/speedalert-update.apk")
        if (downloadedApk.exists() && !downloadedApk.delete()) {
            Log.w("AppUpdate", "Could not remove the downloaded update APK")
        }
        preferences.edit().remove(KEY_UPDATE_INSTALL_STARTED).apply()
    }


    private fun restoreGpsRecordingStatus() {
        val prefs = getSharedPreferences(
            "gps_recording_state",
            Context.MODE_PRIVATE
        )

        val recording = prefs.getBoolean("recording", false)
        val points = prefs.getInt("points", 0)
        val fileName = prefs.getString("file_name", null)

        updateGpsRecordingUi(recording, fileName, points)
    }

    private fun openGpxFiles() {
        startActivity(Intent(this, GpxFilesActivity::class.java))
    }

    private companion object {
        private const val DOCUMENT_MENU_ITEM_ID_BASE = 0x01000000
        const val APP_UPDATE_PREFS = "app_update"
        const val KEY_UPDATE_INSTALL_STARTED = "install_started"
        const val STATE_PENDING_UPDATE_VERSION = "pending_update_version"
        const val STATE_AWAITING_INSTALL_SOURCE_PERMISSION = "awaiting_install_source_permission"
        const val MAX_UPDATE_APK_SIZE = 100L * 1024 * 1024
        const val UPDATE_CHECK_INTERVAL_MS = 30 * 60 * 1000L
        const val CHANGELOG_PREFS = "changelog_prompt"
        const val KEY_LAST_CHANGELOG_PROMPT_UPDATE = "last_prompted_update_time"
    }
}
