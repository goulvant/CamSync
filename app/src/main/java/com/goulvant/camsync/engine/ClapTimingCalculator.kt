package com.goulvant.camsync.engine

import kotlin.math.ceil
import kotlin.math.roundToInt

data class ClapFramePlan(
    val actionCamFps: Int,
    val screenHz: Float,
    val preBlackScreenFrames: Int,
    val whiteFlashScreenFrames: Int,
    val postBlackScreenFrames: Int,
    val actualFlashDurationMs: Double
)

object ClapTimingCalculator {

    const val PRE_BLACK_CAMERA_FRAMES = 2
    const val WHITE_FLASH_CAMERA_FRAMES = 2
    const val POST_BLACK_CAMERA_FRAMES = 5

    /**
     * Calculates the exact number of screen vsync refreshes required for each clap phase
     * using ceiling rounding so the action camera never misses a frame.
     */
    fun calculate(actionCamFps: Int, screenHz: Float): ClapFramePlan {
        val safeFps = actionCamFps.coerceAtLeast(1)
        val safeHz = screenHz.coerceAtLeast(30f)

        val preBlack = screenFramesForCameraFrames(PRE_BLACK_CAMERA_FRAMES, safeFps, safeHz)
        val whiteFlash = screenFramesForCameraFrames(WHITE_FLASH_CAMERA_FRAMES, safeFps, safeHz)
        val postBlack = screenFramesForCameraFrames(POST_BLACK_CAMERA_FRAMES, safeFps, safeHz)
        val actualFlashDurationMs = (whiteFlash * 1000.0) / safeHz

        return ClapFramePlan(
            actionCamFps = safeFps,
            screenHz = safeHz,
            preBlackScreenFrames = preBlack,
            whiteFlashScreenFrames = whiteFlash,
            postBlackScreenFrames = postBlack,
            actualFlashDurationMs = actualFlashDurationMs
        )
    }

    fun screenFramesForCameraFrames(
        cameraFrames: Int,
        actionCamFps: Int,
        screenHz: Float
    ): Int {
        // Subtract a tiny epsilon to avoid floating point overshoot on exact multiples
        // e.g. (2000.0 / 60.0) * 60.0 / 1000.0 = 2.0000000000000004 -> should be 2, not 3.
        val exact = (cameraFrames.toDouble() * screenHz.toDouble()) / actionCamFps.toDouble()
        return ceil(exact - 1e-6).toInt().coerceAtLeast(1)
    }

    /**
     * Picks the best target refresh rate among available rates for a given action-cam FPS.
     * Priority:
     * 1. Highest refresh rate that is an exact multiple of actionCamFps (e.g. 120 Hz for 30/60/120).
     * 2. Otherwise highest available standard rate (preferring 120 > 90 > 60).
     */
    fun chooseBestRefreshRate(availableHz: List<Float>, actionCamFps: Int): Float {
        if (availableHz.isEmpty()) return 60f

        val roundedCandidates = availableHz
            .filter { it >= 55f }
            .ifEmpty { availableHz }

        val exactMultiples = roundedCandidates.filter { hz ->
            val roundedHz = hz.roundToInt()
            roundedHz >= actionCamFps && roundedHz % actionCamFps == 0
        }

        if (exactMultiples.isNotEmpty()) {
            return exactMultiples.maxOrNull() ?: 60f
        }

        return roundedCandidates.maxOrNull() ?: 60f
    }
}
