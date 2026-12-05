package dev.english.coach.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.fasterxml.jackson.databind.ObjectMapper
import dev.english.coach.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class Release(val versionCode: Int, val name: String, val notes: String, val apkUrl: String)

/**
 * Self-updater: GitHub Actions publishes a release "v<run number>" with the APK on every push to main.
 * The app compares that number with its own versionCode, downloads the APK and hands it to the installer.
 */
object Updater {
    private val http = OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).build()
    private val mapper = ObjectMapper()

    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("https://api.github.com/repos/${BuildConfig.UPDATE_REPO}/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val json = mapper.readTree(resp.body?.string() ?: return@withContext null)
            val code = json.path("tag_name").asText().removePrefix("v").toIntOrNull() ?: return@withContext null
            val apk = json.path("assets").firstOrNull { it.path("name").asText().endsWith(".apk") }
                ?: return@withContext null
            Release(code, json.path("name").asText(), json.path("body").asText(), apk.path("browser_download_url").asText())
        }
    }

    fun isNewer(r: Release?): Boolean = r != null && r.versionCode > BuildConfig.VERSION_CODE

    suspend fun download(context: Context, r: Release, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val out = File(dir, "english-coach-${r.versionCode}.apk")
        http.newCall(Request.Builder().url(r.apkUrl).build()).execute().use { resp ->
            if (!resp.isSuccessful) error("Download failed: HTTP ${resp.code}")
            val body = resp.body ?: error("Empty download")
            val total = body.contentLength().toFloat()
            body.byteStream().use { input ->
                out.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    var read = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        output.write(buf, 0, n)
                        read += n
                        if (total > 0) onProgress(read / total)
                    }
                }
            }
        }
        out
    }

    /** Opens the system installer, or the "install unknown apps" permission screen if needed. Returns false in the latter case. */
    fun install(context: Context, apk: File): Boolean {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return true
    }
}
