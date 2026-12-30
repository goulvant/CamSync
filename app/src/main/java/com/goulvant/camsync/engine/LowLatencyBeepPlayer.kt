package com.goulvant.camsync.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Low-latency PCM sine-wave beep generator using Android's static AudioTrack.
 * Pre-renders the exact burst duration with a 1 ms fade-in/fade-out to avoid clicks/pops.
 */
class LowLatencyBeepPlayer {

    companion object {
        private const val SAMPLE_RATE = 48_000
        private const val MAX_BEEP_SAMPLES = 48_000 // 1 second max
        private const val FADE_MS = 1.0
    }

    private var audioTrack: AudioTrack? = null

    fun prepare(durationMs: Double, frequencyHz: Int): Boolean {
        release()
        if (!durationMs.isFinite() || durationMs <= 0.0) {
            return false
        }

        val totalSamples = ((durationMs / 1000.0) * SAMPLE_RATE)
            .roundToInt()
            .coerceIn(64, MAX_BEEP_SAMPLES)
        val safeFrequencyHz = frequencyHz.coerceIn(500, 4000)
        val fadeSamples = ((FADE_MS / 1000.0) * SAMPLE_RATE).roundToInt()
            .coerceAtMost(totalSamples / 3)
            .coerceAtLeast(1)

        val pcmData = ShortArray(totalSamples)
        val angularFreq = 2.0 * PI * safeFrequencyHz.toDouble() / SAMPLE_RATE.toDouble()

        for (i in 0 until totalSamples) {
            val envelope = when {
                i < fadeSamples -> i.toDouble() / fadeSamples.toDouble()
                i >= totalSamples - fadeSamples -> (totalSamples - 1 - i).toDouble() / fadeSamples.toDouble()
                else -> 1.0
            }
            val sample = sin(angularFreq * i) * envelope * 0.92
            pcmData[i] = (sample * Short.MAX_VALUE).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        val bufferSizeBytes = pcmData.size * 2 // 16-bit PCM = 2 bytes per sample
        var createdTrack: AudioTrack? = null

        return try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSizeBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
            createdTrack = track

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                runCatching { track.release() }
                return false
            }

            val written = track.write(pcmData, 0, pcmData.size)
            if (written != pcmData.size) {
                runCatching { track.release() }
                return false
            }

            audioTrack = track
            true
        } catch (_: Exception) {
            createdTrack?.let { runCatching { it.release() } }
            audioTrack = null
            false
        }
    }

    fun play() {
        val track = audioTrack ?: return
        if (track.state == AudioTrack.STATE_INITIALIZED) {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.play()
            }
        }
    }

    fun stop() {
        val track = audioTrack ?: return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        }
    }

    fun release() {
        audioTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            }
            runCatching {
                track.release()
            }
        }
        audioTrack = null
    }
}
