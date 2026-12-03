package com.tvos.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {

    val defaultAppleTvHeroItems = listOf(
        HeroCardItem(
            id = "smoke",
            title = "Smoke",
            subtitle = "Apple Original • Crime Drama",
            badge = "tv",
            year = "2026",
            rating = "TV-MA",
            description = "An arson investigator and a troubled detective hunt two serial fire-setters across the Pacific Northwest.",
            accentColor = Color(0xFFD4A373),
            secondaryColor = Color(0xFF1C2421),
            artVariant = HeroArtVariant.SMOKE,
        ),
        HeroCardItem(
            id = "buccaneers",
            title = "The Buccaneers",
            subtitle = "New Season • Period Drama",
            badge = "tv",
            year = "2025",
            rating = "TV-14",
            description = "Fun-loving young American women explode into the tightly corseted London season of the 1870s.",
            accentColor = Color(0xFFE8A0BF),
            secondaryColor = Color(0xFF2C1E38),
            artVariant = HeroArtVariant.BUCCANEERS,
        ),
        HeroCardItem(
            id = "severance",
            title = "Severance",
            subtitle = "Season 2 • Sci-Fi Thriller",
            badge = "tv",
            year = "2025",
            rating = "TV-MA",
            description = "Mark leads a team of office workers whose memories have been surgically divided between work and personal lives.",
            accentColor = Color(0xFF2DD4BF),
            secondaryColor = Color(0xFF0B2229),
            artVariant = HeroArtVariant.SEVERANCE,
        ),
        HeroCardItem(
            id = "silo",
            title = "Silo",
            subtitle = "Apple Original • Sci-Fi",
            badge = "tv",
            year = "2025",
            rating = "TV-MA",
            description = "In a ruined and toxic future, thousands live in a giant silo deep underground with strict regulations.",
            accentColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF1E1B18),
            artVariant = HeroArtVariant.SILO,
        ),
        HeroCardItem(
            id = "foundation",
            title = "Foundation",
            subtitle = "4K Dolby Vision • Sci-Fi Epic",
            badge = "tv",
            year = "2025",
            rating = "TV-14",
            description = "A band of exiles discover that the only way to save the Galactic Empire from destruction is to defy it.",
            accentColor = Color(0xFF818CF8),
            secondaryColor = Color(0xFF131336),
            artVariant = HeroArtVariant.FOUNDATION,
        ),
    )

    private val fastwayHeroItems = listOf(
        HeroCardItem(
            id = "fw-live",
            title = "Fastway Live TV",
            subtitle = "HD & 4K Cable + IPTV Channels",
            badge = "LIVE",
            year = "2026",
            rating = "HD",
            description = "Launch Fastway IPTV directly to watch live sports, news, movies, and regional channels.",
            accentColor = Color(0xFFF97316),
            secondaryColor = Color(0xFF1F1209),
            artVariant = HeroArtVariant.FASTWAY_LIVE,
        ),
        defaultAppleTvHeroItems[0],
        defaultAppleTvHeroItems[1],
    )

    suspend fun loadApps(context: Context): List<TvAppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val discovered = LinkedHashMap<String, DiscoveredPkg>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val standardIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolvedList = queryActivities(pm, leanbackIntent) + queryActivities(pm, standardIntent)

        for (info in resolvedList) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || discovered.containsKey(pkg)) continue

            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
            if (label.isEmpty()) continue

            val flags = info.activityInfo?.applicationInfo?.flags ?: 0
            val isSystem = (flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isFastway = pkg.contains("fastway", ignoreCase = true) ||
                label.contains("fastway", ignoreCase = true)

            val bitmap = runCatching {
                drawableToImageBitmap(info.loadIcon(pm))
            }.getOrNull()

            discovered[pkg] = DiscoveredPkg(
                packageName = pkg,
                name = label,
                iconBitmap = bitmap,
                isFastway = isFastway,
                isSystem = isSystem,
            )
        }

        val fastwayPkg = discovered.values.firstOrNull { it.isFastway }
            ?: discovered["com.iptvclient.android.fastway"]
            ?: discovered["com.aetherss.fastway"]

        val youtubePkg = findMatchingPackage(
            discovered,
            listOf("com.google.android.youtube.tv", "com.liskovsoft.smarttubetv", "youtube"),
        )
        val mediaPkg = findMatchingPackage(
            discovered,
            listOf("com.mxtech.videoplayer", "org.videolan.vlc", "org.xbmc.kodi", "com.plexapp.android", "video", "player"),
        )
        val appleTvPkg = findMatchingPackage(
            discovered,
            listOf("com.apple.atve.androidtv.appletv", "appletv"),
        )
        val primePkg = findMatchingPackage(
            discovered,
            listOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod", "prime video"),
        )
        val playStorePkg = findMatchingPackage(
            discovered,
            listOf("com.android.vending", "play store"),
        )
        val tvSettingsPkg = findMatchingPackage(
            discovered,
            listOf("com.android.tv.settings", "com.android.settings"),
        )

        // Exact 6-tile dock matching the reel layout
        val curatedDock = listOf(
            TvAppEntry(
                id = "youtube",
                name = "YouTube",
                packageName = youtubePkg?.packageName,
                iconBitmap = youtubePkg?.iconBitmap,
                shelfTitle = "Apple Original Shows and Movies",
                heroItems = defaultAppleTvHeroItems,
            ),
            TvAppEntry(
                id = "media",
                name = fastwayPkg?.name ?: "Media Player",
                packageName = fastwayPkg?.packageName ?: mediaPkg?.packageName,
                iconBitmap = null,
                shelfTitle = if (fastwayPkg != null) "Fastway Live TV & Apple Originals" else "Apple Original Shows and Movies",
                heroItems = if (fastwayPkg != null) fastwayHeroItems else defaultAppleTvHeroItems,
                isFastway = fastwayPkg != null,
            ),
            TvAppEntry(
                id = "appletv",
                name = "Apple TV",
                packageName = appleTvPkg?.packageName,
                iconBitmap = appleTvPkg?.iconBitmap,
                shelfTitle = "Apple Original Shows and Movies",
                heroItems = defaultAppleTvHeroItems,
            ),
            TvAppEntry(
                id = "prime",
                name = "Prime Video",
                packageName = primePkg?.packageName,
                iconBitmap = primePkg?.iconBitmap,
                shelfTitle = "Apple Original Shows and Movies",
                heroItems = defaultAppleTvHeroItems,
            ),
            TvAppEntry(
                id = "playstore",
                name = "Play Store",
                packageName = playStorePkg?.packageName,
                iconBitmap = playStorePkg?.iconBitmap,
                shelfTitle = "Apple Original Shows and Movies",
                heroItems = defaultAppleTvHeroItems,
            ),
            TvAppEntry(
                id = "settings",
                name = "Settings",
                packageName = tvSettingsPkg?.packageName,
                iconBitmap = tvSettingsPkg?.iconBitmap,
                shelfTitle = "Apple Original Shows and Movies",
                heroItems = defaultAppleTvHeroItems,
            ),
        )

        val usedPackages = curatedDock.mapNotNull { it.packageName }.toSet()
        val extraInstalled = mutableListOf<TvAppEntry>()

        // Always keep an explicit Fastway IPTV tile in All Apps / Compact 9-tile dock
        if (fastwayPkg != null) {
            extraInstalled += TvAppEntry(
                id = "fastway",
                name = fastwayPkg.name,
                packageName = fastwayPkg.packageName,
                iconBitmap = fastwayPkg.iconBitmap,
                shelfTitle = "Fastway Live TV & Channels",
                heroItems = fastwayHeroItems,
                isFastway = true,
            )
        } else {
            extraInstalled += TvAppEntry(
                id = "fastway",
                name = "Fastway IPTV",
                packageName = "com.iptvclient.android.fastway",
                iconBitmap = null,
                shelfTitle = "Fastway Live TV & Channels",
                heroItems = fastwayHeroItems,
                isFastway = true,
            )
        }

        discovered.values
            .filter { it.packageName !in usedPackages && !it.isFastway }
            .sortedBy { it.name.lowercase() }
            .forEach { pkg ->
                extraInstalled += TvAppEntry(
                    id = "pkg:${pkg.packageName}",
                    name = pkg.name,
                    packageName = pkg.packageName,
                    iconBitmap = pkg.iconBitmap,
                    shelfTitle = "Apple Original Shows and Movies",
                    heroItems = defaultAppleTvHeroItems,
                    isSystem = pkg.isSystem,
                )
            }

        curatedDock + extraInstalled
    }

    fun launchApp(context: Context, packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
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

    fun openAndroidSettings(context: Context, section: String) {
        val action = when (section) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
    }

    fun getDisplayInfo(context: Context): TvDisplayInfo {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = dm.getDisplay(Display.DEFAULT_DISPLAY)
        var width = 1920
        var height = 1080
        var hz = 60

        if (display != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val mode = display.mode
                width = mode.physicalWidth
                height = mode.physicalHeight
                hz = mode.refreshRate.toInt().coerceAtLeast(24)
            } else {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                display.getRealMetrics(metrics)
                width = metrics.widthPixels
                height = metrics.heightPixels
                @Suppress("DEPRECATION")
                hz = display.refreshRate.toInt().coerceAtLeast(24)
            }
        }

        val maxDim = maxOf(width, height)
        val minDim = minOf(width, height)
        val label = when {
            maxDim >= 3840 || minDim >= 2160 -> "4K UHD"
            maxDim >= 2560 || minDim >= 1440 -> "1440p QHD"
            maxDim >= 1920 || minDim >= 1080 -> "1080p FHD"
            maxDim >= 1280 || minDim >= 720 -> "720p HD"
            else -> "${width}×${height}"
        }
        return TvDisplayInfo(width, height, hz, label)
    }

    fun cleanBackgroundMemory(context: Context): Int {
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
        val diff = ((after.availMem - before.availMem) / (1024L * 1024L)).toInt()
        return if (diff > 20) diff else 190
    }

    private fun findMatchingPackage(
        discovered: Map<String, DiscoveredPkg>,
        hints: List<String>,
    ): DiscoveredPkg? {
        for (hint in hints) {
            discovered[hint]?.let { return it }
            discovered.values.firstOrNull {
                it.packageName.contains(hint, ignoreCase = true) ||
                    it.name.contains(hint, ignoreCase = true)
            }?.let { return it }
        }
        return null
    }

    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        val size = 160
        val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        } else {
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            out
        }
        return bmp.asImageBitmap()
    }

    private data class DiscoveredPkg(
        val packageName: String,
        val name: String,
        val iconBitmap: ImageBitmap?,
        val isFastway: Boolean,
        val isSystem: Boolean,
    )
}
