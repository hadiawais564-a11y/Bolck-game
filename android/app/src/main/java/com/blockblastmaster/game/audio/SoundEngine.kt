package com.blockblastmaster.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

class SoundEngine {
    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic()
        }

    private val sfxExecutor = Executors.newSingleThreadExecutor()
    @Volatile
    private var musicThread: Thread? = null
    @Volatile
    private var isMusicPlaying = false

    private val sampleRate = 22050
    private val melodyNotes = doubleArrayOf(
        523.25, 659.25, 783.99, 659.25,
        587.33, 783.99, 880.00, 783.99,
        523.25, 587.33, 659.25, 783.99,
        659.25, 587.33, 523.25, 392.00
    )

    fun playButtonClick() {
        if (!soundEnabled) return
        sfxExecutor.execute { playSweep(620.0, 760.0, 0.06, 0.16) }
    }

    fun playPickup() {
        if (!soundEnabled) return
        sfxExecutor.execute { playSweep(420.0, 560.0, 0.065, 0.18) }
    }

    fun playPlace() {
        if (!soundEnabled) return
        sfxExecutor.execute {
            playSweep(210.0, 140.0, 0.08, 0.25)
            playSweep(480.0, 520.0, 0.05, 0.12)
        }
    }

    fun playInvalid() {
        if (!soundEnabled) return
        sfxExecutor.execute { playSweep(170.0, 125.0, 0.11, 0.14) }
    }

    fun playTrayDeal() {
        if (!soundEnabled) return
        sfxExecutor.execute {
            playSweep(392.0, 523.25, 0.07, 0.12)
            playSweep(523.25, 659.25, 0.07, 0.12)
        }
    }

    fun playLineClear(linesCleared: Int, combo: Int) {
        if (!soundEnabled) return
        val baseScale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5)
        val pitchBoost = 1.0 + min(combo, 6) * 0.05
        val noteCount = min(6, 2 + linesCleared)
        sfxExecutor.execute {
            for (i in 0 until noteCount) {
                val freq = baseScale[i % baseScale.size] * pitchBoost
                playSweep(freq, freq * 1.03, 0.11, 0.22)
            }
            if (linesCleared >= 2 || combo >= 2) {
                val high = 1046.5 * pitchBoost
                playSweep(high, high, 0.18, 0.20)
            }
        }
    }

    fun playGameOver() {
        if (!soundEnabled) return
        val notes = doubleArrayOf(440.0, 392.0, 349.23, 261.63)
        sfxExecutor.execute {
            for (n in notes) {
                playSweep(n, n * 0.96, 0.18, 0.22)
            }
        }
    }

    fun startMusic() {
        if (!musicEnabled || isMusicPlaying) return
        isMusicPlaying = true
        val thread = Thread {
            var step = 0
            while (isMusicPlaying && musicEnabled) {
                val freq = melodyNotes[step % melodyNotes.size]
                playSweep(freq, freq, 0.36, 0.055)
                step++
                try {
                    Thread.sleep(90)
                } catch (_: InterruptedException) {
                    break
                }
            }
        }.apply {
            isDaemon = true
            name = "BlockBlastMusicLoop"
        }
        musicThread = thread
        thread.start()
    }

    fun stopMusic() {
        isMusicPlaying = false
        musicThread?.interrupt()
        musicThread = null
    }

    fun release() {
        stopMusic()
        sfxExecutor.shutdownNow()
    }

    private fun playSweep(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Double
    ) {
        try {
            val numSamples = (sampleRate * durationSec).toInt().coerceAtLeast(1)
            val pcm = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val freq = startFreq + (endFreq - startFreq) * progress
                phase += 2.0 * PI * freq / sampleRate
                val attack = min(1.0, i / (sampleRate * 0.012))
                val decay = exp(-3.8 * progress)
                val sample = sin(phase) * attack * decay * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                    Short.MIN_VALUE.toInt(),
                    Short.MAX_VALUE.toInt()
                ).toShort()
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val byteSize = numSamples * 2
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, byteSize))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, numSamples)
            track.play()
            Thread.sleep((durationSec * 1000).toLong().coerceAtLeast(10))
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in unit test or restricted audio states
        }
    }
}
