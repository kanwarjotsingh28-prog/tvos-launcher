package com.tvos.launcher

import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    private lateinit var displayManager: DisplayManager
    private var displayInfoState by mutableStateOf(TvDisplayInfo(1920, 1080, 60, "1080p FHD"))
    private var scaleModeState by mutableStateOf(ResolutionScaleMode.AUTO)
    private var menuTriggerCount by mutableIntStateOf(0)

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshDisplayMetrics()
        override fun onDisplayRemoved(displayId: Int) = refreshDisplayMetrics()
        override fun onDisplayChanged(displayId: Int) = refreshDisplayMetrics()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableImmersiveTvMode()

        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        displayManager.registerDisplayListener(displayListener, null)
        refreshDisplayMetrics()

        setContent {
            val metrics = resources.displayMetrics
            val screenWidthPx = metrics.widthPixels.toFloat().coerceAtLeast(640f)
            val screenHeightPx = metrics.heightPixels.toFloat().coerceAtLeast(360f)

            // Reference TV viewport: 1120dp × 630dp (so 720p, 1080p, 4K all scale identically)
            val autoDensity = minOf(screenWidthPx / 1120f, screenHeightPx / 630f)
            val targetDensity = when (scaleModeState) {
                ResolutionScaleMode.AUTO -> autoDensity
                ResolutionScaleMode.HD_720 -> minOf(screenWidthPx / 1020f, screenHeightPx / 574f)
                ResolutionScaleMode.FHD_1080 -> minOf(screenWidthPx / 1120f, screenHeightPx / 630f)
                ResolutionScaleMode.UHD_4K -> minOf(screenWidthPx / 1280f, screenHeightPx / 720f)
            }.coerceIn(0.6f, 4.5f)

            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = targetDensity,
                    fontScale = currentDensity.fontScale.coerceIn(0.95f, 1.05f),
                ),
            ) {
                TvOSHomeScreen(
                    displayInfo = displayInfoState,
                    scaleMode = scaleModeState,
                    onScaleModeChange = { scaleModeState = it },
                    menuTriggerCount = menuTriggerCount,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveTvMode()
        refreshDisplayMetrics()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshDisplayMetrics()
    }

    override fun onDestroy() {
        displayManager.unregisterDisplayListener(displayListener)
        super.onDestroy()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_INFO) {
            menuTriggerCount += 1
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun refreshDisplayMetrics() {
        displayInfoState = AppRepository.getDisplayInfo(this)
    }

    private fun enableImmersiveTvMode() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
