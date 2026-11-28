package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class SoundRequest(
    val startHz: Double,
    val endHz: Double,
    val durationMs: Int,
    val volume: Float
)

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val soundChannel = Channel<SoundRequest>(capacity = Channel.CONFLATED)

    @Volatile
    var enabled: Boolean = true

    init {
        scope.launch {
            for (req in soundChannel) {
                if (enabled) {
                    emitPcm(req.startHz, req.endHz, req.durationMs, req.volume)
                }
            }
        }
    }

    fun playKeyHit() {
        if (!enabled) return
        soundChannel.trySend(SoundRequest(660.0, 660.0, 24, 0.14f))
    }

    fun playKeyError() {
        if (!enabled) return
        soundChannel.trySend(SoundRequest(190.0, 160.0, 55, 0.20f))
    }

    fun playLaser() {
        if (!enabled) return
        soundChannel.trySend(SoundRequest(980.0, 360.0, 60, 0.18f))
    }

    fun playExplosion() {
        if (!enabled) return
        soundChannel.trySend(SoundRequest(280.0, 70.0, 110, 0.22f))
    }

    fun playSuccess() {
        if (!enabled) return
        soundChannel.trySend(SoundRequest(520.0, 880.0, 140, 0.20f))
    }

    private fun emitPcm(startHz: Double, endHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val progress = i.toDouble() / count.toDouble()
            val t = i.toDouble() / sampleRate.toDouble()
            val freq = startHz + (endHz - startHz) * progress
            val env = 1.0 - progress
            val v = (sin(2.0 * PI * freq * t) * env * volume).coerceIn(-1.0, 1.0)
            buffer[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }

        var track: AudioTrack? = null
        try {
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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 8L)
        } catch (_: Throwable) {
            // Safe fallback on muted/headless audio environments
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    fun release() {
        soundChannel.close()
        scope.cancel()
    }
}
