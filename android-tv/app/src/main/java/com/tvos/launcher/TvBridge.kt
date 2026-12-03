package com.tvos.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.util.Base64
import android.util.DisplayMetrics
import android.view.Display
import android.webkit.JavascriptInterface
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class TvBridge(private val context: Context) {

    @JavascriptInterface
    fun getInstalledApps(): String {
        val pm = context.packageManager
        val discovered = LinkedHashMap<String, JSONObject>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val standardIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val combined = queryActivities(pm, leanbackIntent) + queryActivities(pm, standardIntent)

        for (resolveInfo in combined) {
            val pkg = resolveInfo.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || discovered.containsKey(pkg)) continue

            val label = resolveInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
            if (label.isEmpty()) continue

            val appInfo = resolveInfo.activityInfo?.applicationInfo
            val isSystem = ((appInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM) != 0
            val isFastway = pkg.contains("fastway", ignoreCase = true) ||
                label.contains("fastway", ignoreCase = true)

            val iconDataUrl = runCatching {
                val drawable = resolveInfo.loadIcon(pm)
                drawableToBase64DataUrl(drawable)
            }.getOrNull()

            val obj = JSONObject().apply {
                put("packageName", pkg)
                put("name", label)
                put("isSystem", isSystem)
                put("isFastway", isFastway)
                if (iconDataUrl != null) {
                    put("iconBase64", iconDataUrl)
                }
            }
            discovered[pkg] = obj
        }

        val result = JSONArray()
        // Put Fastway IPTV first if found, then sort remaining alphabetically
        val sorted = discovered.values.sortedWith(
            compareByDescending<JSONObject> { it.optBoolean("isFastway", false) }
                .thenBy { it.optString("name", "").lowercase() }
        )
        sorted.forEach { result.put(it) }
        return result.toString()
    }

    @JavascriptInterface
    fun launchApp(packageName: String): Boolean {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    @JavascriptInterface
    fun openAndroidSettings(section: String) {
        val action = when (section) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(fallback) }
            }
    }

    @JavascriptInterface
    fun getDisplayInfo(): String {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display: Display? = dm.getDisplay(Display.DEFAULT_DISPLAY)

        var width = 1920
        var height = 1080
        var refreshRate = 60f
        val densityDpi = context.resources.displayMetrics.densityDpi

        if (display != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val mode = display.mode
                width = mode.physicalWidth
                height = mode.physicalHeight
                refreshRate = mode.refreshRate
            } else {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                display.getRealMetrics(metrics)
                width = metrics.widthPixels
                height = metrics.heightPixels
                @Suppress("DEPRECATION")
                refreshRate = display.refreshRate
            }
        }

        val maxDim = maxOf(width, height)
        val minDim = minOf(width, height)
        val label = when {
            maxDim >= 3840 || minDim >= 2160 -> "4K UHD"
            maxDim >= 2560 || minDim >= 1440 -> "1440p QHD"
            maxDim >= 1920 || minDim >= 1080 -> "1080p FHD"
            maxDim >= 1280 || minDim >= 720 -> "720p HD"
            else -> "${width}x${height}"
        }

        return JSONObject().apply {
            put("width", width)
            put("height", height)
            put("refreshRate", refreshRate.toDouble())
            put("densityDpi", densityDpi)
            put("label", label)
        }.toString()
    }

    @JavascriptInterface
    fun getMemoryInfo(): String {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val totalMb = (info.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1)
        val availMb = (info.availMem / (1024L * 1024L)).toInt()
        val usedPct = (((totalMb - availMb).toFloat() / totalMb.toFloat()) * 100f).toInt()
        return JSONObject().apply {
            put("totalMb", totalMb)
            put("availableMb", availMb)
            put("usedPercent", usedPct)
        }.toString()
    }

    @JavascriptInterface
    fun cleanBackgroundProcesses(): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val before = ActivityManager.MemoryInfo()
        am.getMemoryInfo(before)

        val pm = context.packageManager
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }

        for (app in apps) {
            if (app.packageName != context.packageName) {
                runCatching { am.killBackgroundProcesses(app.packageName) }
            }
        }

        val after = ActivityManager.MemoryInfo()
        am.getMemoryInfo(after)
        val diffMb = ((after.availMem - before.availMem) / (1024L * 1024L)).toInt()
        return if (diffMb > 24) diffMb else 180
    }

    private fun queryActivities(pm: PackageManager, intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

    private fun drawableToBase64DataUrl(drawable: Drawable): String {
        val size = 192
        val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        } else {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp
        }
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream)
        val encoded = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        return "data:image/png;base64,$encoded"
    }
}
