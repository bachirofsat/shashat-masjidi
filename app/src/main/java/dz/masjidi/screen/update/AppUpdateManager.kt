package dz.masjidi.screen.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class RemoteUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val mandatory: Boolean = false
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: RemoteUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateCheckResult()
    data class OfflineOrError(val reason: String) : UpdateCheckResult()
}

/**
 * In-app OTA Updater for Shashat Masjidi:
 * - Checks https://bachirofsat.github.io/shashat-masjidi/version.json when internet is available
 * - Completely silent & non-blocking when offline (app stays 100% offline-capable)
 * - Downloads the signed APK with live progress % and launches Android Installer via FileProvider
 */
class AppUpdateManager(private val context: Context) {

    companion object {
        const val DEFAULT_MANIFEST_URL = "https://bachirofsat.github.io/shashat-masjidi/version.json"
        const val DEFAULT_APK_URL = "https://bachirofsat.github.io/shashat-masjidi/shashat-masjidi.apk"
    }

    fun getCurrentVersionCode(): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            1
        }
    }

    fun getCurrentVersionName(): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }

    /**
     * Deletes any leftover downloaded APK files from cacheDir/updates after an update is installed.
     */
    fun cleanupOldUpdateFiles() {
        try {
            val updatesDir = File(context.cacheDir, "updates")
            if (updatesDir.exists() && updatesDir.isDirectory) {
                updatesDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.endsWith(".apk")) {
                        file.delete()
                    }
                }
            }
        } catch (_: Exception) {
            // Safe to ignore
        }
    }

    fun checkForUpdate(manifestUrl: String = DEFAULT_MANIFEST_URL): UpdateCheckResult {
        val currentCode = getCurrentVersionCode()
        val currentName = getCurrentVersionName()
        return try {
            val url = URL("$manifestUrl?t=${System.currentTimeMillis()}")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 6000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return UpdateCheckResult.OfflineOrError("تعذر الاتصال بخادم التحديثات (HTTP $code)")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val obj = JSONObject(body)
            val remoteCode = obj.optInt("versionCode", 0)
            val remoteName = obj.optString("versionName", "")
            val apkUrl = obj.optString("apkUrl", DEFAULT_APK_URL).ifBlank { DEFAULT_APK_URL }
            val notes = obj.optString("releaseNotes", "تحسينات وتحديثات جديدة لتطبيق شاشة مسجدي.")
            val mandatory = obj.optBoolean("mandatory", false)

            if (remoteCode > currentCode && remoteName.isNotBlank()) {
                UpdateCheckResult.UpdateAvailable(
                    RemoteUpdateInfo(
                        versionCode = remoteCode,
                        versionName = remoteName,
                        apkUrl = apkUrl,
                        releaseNotes = notes,
                        mandatory = mandatory
                    )
                )
            } else {
                UpdateCheckResult.UpToDate(currentName, currentCode)
            }
        } catch (_: Exception) {
            UpdateCheckResult.OfflineOrError("لا يوجد اتصال بالأنترنت حالياً — التطبيق يعمل بدون أنترنت")
        }
    }

    fun downloadApk(
        apkUrl: String,
        onProgress: (percent: Int) -> Unit
    ): File? {
        return try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "shashat-masjidi-update.apk")
            if (outFile.exists()) outFile.delete()

            val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 30000
                instanceFollowRedirects = true
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return null
            }

            val totalBytes = conn.contentLengthLong
            var downloaded = 0L
            var lastPct = -1

            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastPct) {
                                lastPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }
            conn.disconnect()
            if (outFile.exists() && outFile.length() > 100_000L) {
                onProgress(100)
                outFile
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    fun launchApkInstaller(apkFile: File): Boolean {
        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
