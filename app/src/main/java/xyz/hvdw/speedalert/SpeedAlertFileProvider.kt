package xyz.hvdw.speedalert

import android.net.Uri
import androidx.core.content.FileProvider

class SpeedAlertFileProvider : FileProvider() {
    override fun getType(uri: Uri): String? {
        return if (uri.lastPathSegment?.endsWith(".gpx", ignoreCase = true) == true) {
            "application/gpx+xml"
        } else {
            super.getType(uri)
        }
    }
}
