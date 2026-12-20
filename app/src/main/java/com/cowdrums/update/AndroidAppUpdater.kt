package com.cowdrums.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.cowdrums.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseUpdateInfo(
    val version: String,
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val assetName: String?,
    val downloadUrl: String?,
    val assetSizeBytes: Long
)

object AndroidAppUpdater {
    private const val REPO_OWNER = "OmgItsThecow"
    private const val REPO_NAME = "CowDrums"
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    private const val PREFS_NAME = "cowdrums_updater"

    private val json = Json { ignoreUnknownKeys = true }

    val currentVersion: String
        get() = BuildConfig.VERSION_NAME

    fun isAutoCheckEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean("auto_check", true)

    fun setAutoCheckEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("auto_check", enabled)
            .apply()
    }

    fun getSkippedVersion(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("skipped_version", null)
            ?.takeIf { it.isNotBlank() }

    fun setSkippedVersion(context: Context, version: String?) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .apply {
                if (version.isNullOrBlank()) remove("skipped_version")
                else putString("skipped_version", version)
            }
            .apply()
    }

    fun isNewerVersion(remote: String, current: String = currentVersion): Boolean {
        val rParts = parseVersionParts(remote)
        val cParts = parseVersionParts(current)
        val len = maxOf(rParts.size, cParts.size)
        for (i in 0 until len) {
            val rv = rParts.getOrElse(i) { 0 }
            val cv = cParts.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore('-')
        return cleaned.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    fun checkForUpdate(context: Context, includeSkipped: Boolean = false): Result<ReleaseUpdateInfo?> = runCatching {
        val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 10000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "CowDrums-Android/$currentVersion")
        }
        try {
            val code = conn.responseCode
            if (code == 404) return@runCatching null
            if (code !in 200..299) {
                error("Update check returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = json.parseToJsonElement(body).jsonObject
            val tag = root["tag_name"]?.jsonPrimitive?.content ?: return@runCatching null
            val cleanVer = tag.removePrefix("v").removePrefix("V")

            if (!isNewerVersion(cleanVer, currentVersion)) {
                return@runCatching null
            }
            if (!includeSkipped && getSkippedVersion(context) == cleanVer) {
                return@runCatching null
            }

            val title = root["name"]?.jsonPrimitive?.content?.ifBlank { "CowDrums $tag" } ?: "CowDrums $tag"
            val notes = root["body"]?.jsonPrimitive?.content ?: ""
            val htmlUrl = root["html_url"]?.jsonPrimitive?.content ?: RELEASES_PAGE_URL

            var assetName: String? = null
            var downloadUrl: String? = null
            var assetSize = 0L

            val assets = root["assets"]?.jsonArray.orEmpty()
            for (el in assets) {
                val obj = el.jsonObject
                val name = obj["name"]?.jsonPrimitive?.content ?: continue
                if (name.lowercase().endsWith(".apk")) {
                    assetName = name
                    downloadUrl = obj["browser_download_url"]?.jsonPrimitive?.content
                    assetSize = obj["size"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L
                    break
                }
            }

            ReleaseUpdateInfo(
                version = cleanVer,
                tagName = tag,
                title = title,
                notes = notes,
                htmlUrl = htmlUrl,
                assetName = assetName,
                downloadUrl = downloadUrl,
                assetSizeBytes = assetSize
            )
        } finally {
            conn.disconnect()
        }
    }

    fun downloadApk(
        context: Context,
        info: ReleaseUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = runCatching {
        val urlStr = info.downloadUrl ?: error("No APK asset found in release ${info.tagName}")
        val rawName = info.assetName ?: "CowDrums-${info.version}.apk"
        val fileName = File(rawName).name.ifBlank { "CowDrums-${info.version}.apk" }
        val outDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean older cached APKs and stale partial downloads
        outDir.listFiles()?.forEach { if (it.name != fileName) it.delete() }
        val outFile = File(outDir, fileName)
        val tmpFile = File(outDir, "$fileName.part")

        var currentUrl = urlStr
        var redirects = 0
        var conn: HttpURLConnection
        while (true) {
            conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 10000
                readTimeout = 30000
                setRequestProperty("User-Agent", "CowDrums-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (code in 300..399 && redirects < 6) {
                val loc = conn.getHeaderField("Location") ?: error("Redirect missing Location header")
                conn.disconnect()
                currentUrl = loc
                redirects++
            } else {
                break
            }
        }

        try {
            if (conn.responseCode !in 200..299) {
                error("Download failed with HTTP ${conn.responseCode}")
            }
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: info.assetSizeBytes
            conn.inputStream.use { input ->
                var downloaded = 0L
                FileOutputStream(tmpFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var lastReport = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReport >= 80L || downloaded == total) {
                            lastReport = now
                            onProgress(downloaded, total)
                        }
                    }
                }
                if (total > 0L && downloaded != total) {
                    tmpFile.delete()
                    error("Incomplete download ($downloaded / $total bytes)")
                }
                if (outFile.exists()) outFile.delete()
                if (!tmpFile.renameTo(outFile)) {
                    tmpFile.copyTo(outFile, overwrite = true)
                    tmpFile.delete()
                }
            }
            outFile
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Launches the native Android Package Installer for the downloaded APK.
     * If "Install unknown apps" permission is not yet granted for CowDrums, opens that Settings screen.
     */
    fun installDownloadedApk(context: Context, apkFile: File): Result<String> = runCatching {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return@runCatching "Allow \"Install unknown apps\" for CowDrums, then tap Download & Install again."
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        "Launching Android installer for CowDrums update..."
    }

    fun openReleasePage(context: Context, url: String = RELEASES_PAGE_URL) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
