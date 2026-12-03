package com.tvos.launcher

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class GlassTheme(val label: String) {
    LIQUID("Liquid Glass"),
    FROSTED("Frosted"),
    OLED("OLED Dark"),
}

enum class DockLayout(val label: String, val count: Int) {
    STANDARD_6("6-Tile Dock", 6),
    COMPACT_9("9-Tile Grid", 9),
}

enum class ResolutionScaleMode(val label: String) {
    AUTO("Auto"),
    HD_720("720p"),
    FHD_1080("1080p"),
    UHD_4K("4K"),
}

enum class HeroArtVariant {
    SMOKE,
    BUCCANEERS,
    SEVERANCE,
    SILO,
    FOUNDATION,
    FASTWAY_LIVE,
    GENERIC,
}

data class HeroCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String?,
    val year: String?,
    val rating: String?,
    val description: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val artVariant: HeroArtVariant,
)

data class TvAppEntry(
    val id: String,
    val name: String,
    val packageName: String?,
    val iconBitmap: ImageBitmap?,
    val shelfTitle: String,
    val heroItems: List<HeroCardItem>,
    val isFastway: Boolean = false,
    val isSystem: Boolean = false,
)

data class TvDisplayInfo(
    val physicalWidth: Int,
    val physicalHeight: Int,
    val refreshRate: Int,
    val label: String,
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Available(
        val versionCode: Int,
        val versionName: String,
        val apkUrl: String,
    ) : UpdateState
    data class Downloading(val progressPercent: Int) : UpdateState
    data class UpToDate(val versionName: String) : UpdateState
    data class Error(val message: String) : UpdateState
}
