package com.dayform.app.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppVersionInfo(
    val versionName: String,
    val versionCode: Long
)

object AppUpdater {

    fun getCurrentVersion(context: Context): AppVersionInfo {
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.versionCode.toLong()
        }
        return AppVersionInfo(
            versionName = pkgInfo.versionName ?: "1.1.0",
            versionCode = code
        )
    }

    fun canInstallPackages(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    suspend fun saveAutoBackupBeforeUpdate(context: Context, backupJson: String): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "auto_backups").apply { mkdirs() }
        val latest = File(dir, "pre_update_latest.json")
        latest.writeText(backupJson)
        latest
    }

    fun getLastAutoBackupTimestamp(context: Context): Long? {
        val latest = File(File(context.filesDir, "auto_backups"), "pre_update_latest.json")
        return if (latest.exists()) latest.lastModified() else null
    }

    fun findLocalUpdateApk(context: Context): File? {
        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val candidates = listOf(
            File(downloadDir, "redemption_update.apk"),
            File(downloadDir, "Redemption.apk"),
            File(context.cacheDir, "updates/redemption_update.apk")
        )
        return candidates.firstOrNull { it.exists() && it.length() > 1_000_000L }
    }

    suspend fun copyApkFromUri(context: Context, uri: Uri): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val outFile = File(updatesDir, "redemption_update.apk")
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: error("Unable to read selected APK file.")
        outFile
    }

    suspend fun downloadApkFromUrl(context: Context, rawUrl: String): File = withContext(Dispatchers.IO) {
        val cleanUrl = rawUrl.trim()
        require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
            "Enter a valid http:// or https:// APK link."
        }
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val outFile = File(updatesDir, "redemption_update.apk")
        val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }
        conn.connect()
        if (conn.responseCode !in 200..299) {
            error("Download failed (HTTP ${conn.responseCode}).")
        }
        conn.inputStream.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (outFile.length() < 100_000L) {
            error("Downloaded file is not a valid APK.")
        }
        outFile
    }

    fun launchInPlaceInstaller(context: Context, apkFile: File): Boolean {
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return false
        }
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
