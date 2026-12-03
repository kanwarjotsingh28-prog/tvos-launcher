package com.tvos.launcher

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object UpdateChecker {

    private const val VERSION_JSON_URL =
        "https://github.com/kanwarjotsingh28-prog/tvos-launcher/releases/download/latest/version.json"
    private const val DEFAULT_APK_URL =
        "https://github.com/kanwarjotsingh28-prog/tvos-launcher/releases/download/latest/tvos-fastway-launcher.apk"

    suspend fun checkForUpdate(): UpdateState = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                instanceFollowRedirects = true
                setRequestProperty("Cache-Control", "no-cache")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@runCatching UpdateState.UpToDate(BuildConfig.VERSION_NAME)
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", BuildConfig.VERSION_CODE)
            val remoteName = json.optString("versionName", "2.0.$remoteCode")
            val apkUrl = json.optString("apkUrl", DEFAULT_APK_URL)

            if (remoteCode > BuildConfig.VERSION_CODE) {
                UpdateState.Available(remoteCode, remoteName, apkUrl)
            } else {
                UpdateState.UpToDate(BuildConfig.VERSION_NAME)
            }
        }.getOrElse {
            UpdateState.Error(it.message ?: "Unable to check updates")
        }
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Int) -> Unit,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "tvos-fastway-launcher.apk")
            if (outFile.exists()) outFile.delete()

            val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 30000
                instanceFollowRedirects = true
            }
            val totalBytes = conn.contentLength.toLong().coerceAtLeast(1L)

            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastPct = -1
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        if (pct != lastPct) {
                            lastPct = pct
                            onProgress(pct)
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile,
                    )
                } else {
                    android.net.Uri.fromFile(outFile)
                }

                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(installIntent)
            }
        }
    }
}
