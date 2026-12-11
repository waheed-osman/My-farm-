package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight synthesized sound chimes using Android AudioTrack PCM generation.
 */
class FarmSoundPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    fun playPlantPop(isMuted: Boolean) {
        if (isMuted) return
        scope.launch {
            val samples = generateSamples(85) { t, p ->
                val freq = 260.0 + 180.0 * p
                sin(2.0 * PI * freq * t) * exp(-p * 7.0) * 0.35
            }
            playPcm(samples)
        }
    }

    fun playHarvestChime(isMuted: Boolean) {
        if (isMuted) return
        scope.launch {
            val samples = generateSamples(220) { t, p ->
                val freq = if (p < 0.45) 784.0 else 1046.5
                val lp = if (p < 0.45) p / 0.45 else (p - 0.45) / 0.55
                sin(2.0 * PI * freq * t) * exp(-lp * 4.5) * 0.32
            }
            playPcm(samples)
        }
    }

    fun playAnimalCollect(isMuted: Boolean) {
        if (isMuted) return
        scope.launch {
            val samples = generateSamples(260) { t, p ->
                val freq = when {
                    p < 0.33 -> 659.25
                    p < 0.66 -> 880.0
                    else -> 1174.66
                }
                sin(2.0 * PI * freq * t) * sin(PI * p) * 0.30
            }
            playPcm(samples)
        }
    }

    fun playCoinSell(isMuted: Boolean) {
        if (isMuted) return
        scope.launch {
            val samples = generateSamples(240) { t, p ->
                val freq = if (p < 0.4) 987.77 else 1318.51
                val lp = if (p < 0.4) p / 0.4 else (p - 0.4) / 0.6
                sin(2.0 * PI * freq * t) * exp(-lp * 4.0) * 0.32
            }
            playPcm(samples)
        }
    }

    private inline fun generateSamples(
        durationMs: Int,
        wave: (timeSec: Double, progress: Double) -> Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = i.toDouble() / count.coerceAtLeast(1)
            val v = wave(t, p).coerceIn(-1.0, 1.0)
            out[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = (samples.size * 2).coerceAtLeast(minBuf)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 30L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
