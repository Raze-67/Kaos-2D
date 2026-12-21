package com.example.audio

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

object SoundEffects {
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playOrbxChime() {
        playToneSequence(
            listOf(
                ToneSpec(1174.66, 95, 0.32),
                ToneSpec(1567.98, 120, 0.30),
                ToneSpec(2093.00, 180, 0.25),
            )
        )
    }

    fun playReloadClick() {
        playToneSequence(
            listOf(
                ToneSpec(420.0, 45, 0.22),
                ToneSpec(660.0, 55, 0.20),
            )
        )
    }

    fun playSibertronLaugh() {
        playToneSequence(
            listOf(
                ToneSpec(340.0, 80, 0.24),
                ToneSpec(490.0, 75, 0.26),
                ToneSpec(410.0, 75, 0.24),
                ToneSpec(580.0, 90, 0.28),
                ToneSpec(470.0, 120, 0.22),
            )
        )
    }

    fun playVictoryFanfare() {
        playToneSequence(
            listOf(
                ToneSpec(523.25, 110, 0.28),
                ToneSpec(659.25, 110, 0.28),
                ToneSpec(783.99, 130, 0.30),
                ToneSpec(1046.50, 260, 0.34),
            )
        )
    }

    fun playParachutePop() {
        playToneSequence(
            listOf(
                ToneSpec(240.0, 65, 0.24),
                ToneSpec(520.0, 110, 0.22),
            )
        )
    }

    private data class ToneSpec(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playToneSequence(notes: List<ToneSpec>) {
        scope.launch {
            runCatching {
                val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                notes.forEach { note ->
                    val count = (SAMPLE_RATE * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val envelope = exp(-4.8 * (i.toDouble() / count.coerceAtLeast(1)))
                        val wave = (sin(2.0 * PI * note.freqHz * t) * 0.72 +
                            sin(4.0 * PI * note.freqHz * t) * 0.28)
                        val sample = (wave * envelope * note.volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (cursor < pcm.size) pcm[cursor++] = sample.toShort()
                    }
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = notes.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.release()
            }
        }
    }
}
