package com.goulvant.camsync.engine

import android.os.Handler
import android.os.Looper
import android.view.Choreographer
import com.goulvant.camsync.data.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface ClapPhase {
    data object Idle : ClapPhase

    data class PreDelay(
        val remainingSeconds: Int,
        val progress: Float
    ) : ClapPhase

    data class DataSlateBefore(
        val progress: Float
    ) : ClapPhase

    data class Countdown(
        val digit: Int,
        val digitFraction: Float,
        val totalElapsedMs: Long
    ) : ClapPhase

    data class PreBlack(
        val frameIndex: Int,
        val totalFrames: Int
    ) : ClapPhase

    data class WhiteFlash(
        val frameIndex: Int,
        val totalFrames: Int
    ) : ClapPhase

    data class PostBlack(
        val frameIndex: Int,
        val totalFrames: Int
    ) : ClapPhase

    data class DataSlateAfter(
        val progress: Float
    ) : ClapPhase
}

/**
 * Vsync-driven clap sequence state machine backed by Android's Choreographer.
 * Full flow:
 * [Optional PreDelay] -> [Optional DataSlateBefore (default 2s)] -> [Countdown 3-2-1] ->
 * [2 cam frames black] -> [2 cam frames white + beep] -> [5 cam frames black] ->
 * [Optional DataSlateAfter (default 2s)] -> Idle
 */
class ClapSequenceController(
    private val displayController: DisplayRefreshController,
    private val beepPlayer: LowLatencyBeepPlayer,
    private val onClapFinished: () -> Unit,
    private val onAudioUnavailable: () -> Unit = {}
) {
    private val choreographer: Choreographer = Choreographer.getInstance()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _phase = MutableStateFlow<ClapPhase>(ClapPhase.Idle)
    val phase: StateFlow<ClapPhase> = _phase.asStateFlow()

    private val _activePlan = MutableStateFlow<ClapFramePlan?>(null)
    val activePlan: StateFlow<ClapFramePlan?> = _activePlan.asStateFlow()

    private var isRunning = false
    private var preDelayDurationNs = 0L
    private var slateBeforeDurationNs = 0L
    private var countdownDurationNs = 3_000_000_000L // 3 seconds: 3 -> 2 -> 1
    private var slateAfterDurationNs = 0L
    private var sequenceStartNs = 0L

    private var currentPlan = ClapTimingCalculator.calculate(60, 60f)
    private var audioOffsetMs = 0

    // Frame counters once countdown finishes
    private var inFramePhase = false
    private var framePhaseIndex = 0
    private var inPostSlatePhase = false
    private var postSlateStartNs = 0L
    private var beepScheduledOrPlayed = false

    private val pendingAudioRunnable = Runnable {
        if (isRunning) {
            beepPlayer.play()
        }
    }

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!isRunning) return

            if (sequenceStartNs == 0L) {
                sequenceStartNs = frameTimeNanos
            }

            // 5. Optional full-screen Data Slate AFTER the clap sequence
            if (inPostSlatePhase) {
                if (postSlateStartNs == 0L) {
                    postSlateStartNs = frameTimeNanos
                }
                val postElapsedNs = frameTimeNanos - postSlateStartNs
                if (postElapsedNs < slateAfterDurationNs) {
                    val progress = (postElapsedNs.toFloat() / slateAfterDurationNs.toFloat()).coerceIn(0f, 1f)
                    _phase.value = ClapPhase.DataSlateAfter(progress)
                    choreographer.postFrameCallback(this)
                } else {
                    finishSequence()
                }
                return
            }

            val elapsedNs = frameTimeNanos - sequenceStartNs

            // 1. Optional pre-start delay (0, 2, 3, or 5 seconds)
            if (elapsedNs < preDelayDurationNs) {
                val remainingNs = preDelayDurationNs - elapsedNs
                val remainingSec = ((remainingNs + 999_999_999L) / 1_000_000_000L).toInt().coerceAtLeast(1)
                val progress = (elapsedNs.toFloat() / preDelayDurationNs.toFloat()).coerceIn(0f, 1f)
                _phase.value = ClapPhase.PreDelay(remainingSec, progress)
                choreographer.postFrameCallback(this)
                return
            }

            val afterPreDelayNs = elapsedNs - preDelayDurationNs

            // 2. Optional full-screen Data Slate BEFORE countdown (default 2 seconds)
            if (afterPreDelayNs < slateBeforeDurationNs) {
                val progress = (afterPreDelayNs.toFloat() / slateBeforeDurationNs.toFloat()).coerceIn(0f, 1f)
                _phase.value = ClapPhase.DataSlateBefore(progress)
                choreographer.postFrameCallback(this)
                return
            }

            val countdownElapsedNs = afterPreDelayNs - slateBeforeDurationNs

            // 3. Countdown 3 -> 2 -> 1 (1 second each)
            if (!inFramePhase && countdownElapsedNs < countdownDurationNs) {
                val secIndex = (countdownElapsedNs / 1_000_000_000L).toInt().coerceIn(0, 2)
                val digit = 3 - secIndex
                val digitFraction = ((countdownElapsedNs % 1_000_000_000L) / 1_000_000_000.0).toFloat()
                    .coerceIn(0f, 1f)
                val totalElapsedMs = countdownElapsedNs / 1_000_000L

                // Handle negative audio offset (audio must fire before white flash starts)
                if (audioOffsetMs < 0 && !beepScheduledOrPlayed) {
                    val remainingToPreBlackMs = (countdownDurationNs - countdownElapsedNs) / 1_000_000.0
                    val preBlackMs = (currentPlan.preBlackScreenFrames * 1000.0) / currentPlan.screenHz
                    val timeUntilWhiteFlashMs = remainingToPreBlackMs + preBlackMs
                    val leadTimeMs = -audioOffsetMs.toDouble()
                    if (timeUntilWhiteFlashMs <= leadTimeMs) {
                        beepScheduledOrPlayed = true
                        beepPlayer.play()
                    }
                }

                _phase.value = ClapPhase.Countdown(
                    digit = digit,
                    digitFraction = digitFraction,
                    totalElapsedMs = totalElapsedMs
                )
                choreographer.postFrameCallback(this)
                return
            }

            // 4. Exact vsync-counted clap frames:
            //    [2 cam frames black] -> [2 cam frames white + beep] -> [5 cam frames black]
            inFramePhase = true
            val preBlackCount = currentPlan.preBlackScreenFrames
            val whiteCount = currentPlan.whiteFlashScreenFrames
            val postBlackCount = currentPlan.postBlackScreenFrames

            val totalSyncFrames = preBlackCount + whiteCount + postBlackCount

            if (framePhaseIndex < preBlackCount) {
                if (audioOffsetMs < 0 && !beepScheduledOrPlayed) {
                    val framesRemainingToWhite = preBlackCount - framePhaseIndex
                    val msToWhite = (framesRemainingToWhite * 1000.0) / currentPlan.screenHz
                    if (msToWhite <= -audioOffsetMs.toDouble()) {
                        beepScheduledOrPlayed = true
                        beepPlayer.play()
                    }
                }
                _phase.value = ClapPhase.PreBlack(framePhaseIndex, preBlackCount)
            } else if (framePhaseIndex < preBlackCount + whiteCount) {
                val whiteIndex = framePhaseIndex - preBlackCount
                if (whiteIndex == 0 && !beepScheduledOrPlayed) {
                    beepScheduledOrPlayed = true
                    if (audioOffsetMs <= 0) {
                        beepPlayer.play()
                    } else {
                        mainHandler.postDelayed(pendingAudioRunnable, audioOffsetMs.toLong())
                    }
                }
                _phase.value = ClapPhase.WhiteFlash(whiteIndex, whiteCount)
            } else if (framePhaseIndex < totalSyncFrames) {
                val postIndex = framePhaseIndex - preBlackCount - whiteCount
                _phase.value = ClapPhase.PostBlack(postIndex, postBlackCount)
            } else {
                if (slateAfterDurationNs > 0L) {
                    inPostSlatePhase = true
                    postSlateStartNs = frameTimeNanos
                    _phase.value = ClapPhase.DataSlateAfter(0f)
                    choreographer.postFrameCallback(this)
                } else {
                    finishSequence()
                }
                return
            }

            framePhaseIndex++
            choreographer.postFrameCallback(this)
        }
    }

    fun start(settings: AppSettings) {
        if (isRunning) return

        val lockedHz = displayController.lockForClap(
            actionCamFps = settings.actionCamFps.fps,
            useCustomBrightness = settings.useCustomBrightness,
            brightnessPercent = settings.clapBrightnessPercent
        )

        currentPlan = ClapTimingCalculator.calculate(
            actionCamFps = settings.actionCamFps.fps,
            screenHz = lockedHz
        )
        _activePlan.value = currentPlan

        val audioReady = beepPlayer.prepare(
            durationMs = currentPlan.actualFlashDurationMs,
            frequencyHz = settings.beepFrequencyHz
        )
        if (!audioReady) {
            // Keep visual clap running because the visual rising edge is the primary sync reference.
            onAudioUnavailable()
        }

        audioOffsetMs = settings.audioOffsetMs
        preDelayDurationNs = settings.startDelaySeconds * 1_000_000_000L
        slateBeforeDurationNs = if (settings.showSlateBefore) {
            settings.slateBeforeSeconds * 1_000_000_000L
        } else {
            0L
        }
        slateAfterDurationNs = if (settings.showSlateAfter) {
            settings.slateAfterSeconds * 1_000_000_000L
        } else {
            0L
        }

        sequenceStartNs = 0L
        inFramePhase = false
        framePhaseIndex = 0
        inPostSlatePhase = false
        postSlateStartNs = 0L
        beepScheduledOrPlayed = false
        isRunning = true

        choreographer.postFrameCallback(frameCallback)
    }

    fun cancel() {
        if (!isRunning) return
        isRunning = false
        choreographer.removeFrameCallback(frameCallback)
        mainHandler.removeCallbacks(pendingAudioRunnable)
        beepPlayer.stop()
        displayController.restore()
        _phase.value = ClapPhase.Idle
    }

    private fun finishSequence() {
        isRunning = false
        choreographer.removeFrameCallback(frameCallback)
        mainHandler.removeCallbacks(pendingAudioRunnable)
        displayController.restore()
        _phase.value = ClapPhase.Idle
        onClapFinished()
    }

    fun release() {
        cancel()
        beepPlayer.release()
    }
}
