package com.goulvant.camsync.engine

import android.app.Activity
import android.os.Build
import android.view.Display
import android.view.WindowManager
import kotlin.math.abs

/**
 * Locks the display refresh rate to the highest optimal fixed mode (e.g., 120 Hz > 90 Hz > 60 Hz)
 * and applies the configured screen brightness during the clap sequence, then restores defaults.
 */
class DisplayRefreshController(private val activity: Activity) {

    private var savedModeId: Int = 0
    private var savedRefreshRate: Float = 0f
    private var savedBrightness: Float = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    private var isLocked: Boolean = false

    fun getCurrentDisplay(): Display? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }
    }

    fun getActiveRefreshRate(): Float {
        return getCurrentDisplay()?.refreshRate ?: 60f
    }

    fun lockForClap(
        actionCamFps: Int,
        useCustomBrightness: Boolean,
        brightnessPercent: Int
    ): Float {
        val window = activity.window
        val params = window.attributes

        if (!isLocked) {
            savedModeId = params.preferredDisplayModeId
            savedRefreshRate = params.preferredRefreshRate
            savedBrightness = params.screenBrightness
            isLocked = true
        }

        val display = getCurrentDisplay()
        var lockedHz = display?.refreshRate ?: 60f

        if (display != null) {
            val currentMode = display.mode
            val sameResolutionModes = display.supportedModes.filter { mode ->
                mode.physicalWidth == currentMode.physicalWidth &&
                    mode.physicalHeight == currentMode.physicalHeight
            }.ifEmpty { display.supportedModes.toList() }

            val targetHz = ClapTimingCalculator.chooseBestRefreshRate(
                availableHz = sameResolutionModes.map { it.refreshRate },
                actionCamFps = actionCamFps
            )

            val bestMode = sameResolutionModes.minByOrNull { abs(it.refreshRate - targetHz) }
            if (bestMode != null) {
                params.preferredDisplayModeId = bestMode.modeId
                params.preferredRefreshRate = bestMode.refreshRate
                lockedHz = bestMode.refreshRate
            }
        }

        if (useCustomBrightness) {
            params.screenBrightness = (brightnessPercent.coerceIn(20, 100) / 100f)
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = params
        return lockedHz
    }

    fun restore() {
        if (!isLocked) return
        val window = activity.window
        val params = window.attributes
        params.preferredDisplayModeId = savedModeId
        params.preferredRefreshRate = savedRefreshRate
        params.screenBrightness = savedBrightness
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = params
        isLocked = false
    }
}
