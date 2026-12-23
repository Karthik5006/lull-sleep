package com.karthik.lull.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time procedural ambient sound engine using Android AudioTrack.
 * Generates gapless soft rain, ocean waves, cedar wind, and warm harmonic hum
 * with zero bundled audio files and click-free exponential gain smoothing.
 */
class AmbientSoundEngine {
    companion object {
        private const val SAMPLE_RATE = 24000
        private const val CHUNK_SAMPLES = 1024
        private const val TWO_PI = 2.0 * PI
    }

    @Volatile private var targetRain = 0.68f
    @Volatile private var targetWaves = 0.30f
    @Volatile private var targetWind = 0.0f
    @Volatile private var targetHum = 0.20f
    @Volatile private var targetMaster = 0.0f
    @Volatile private var fadeFactor = 1.0f
    @Volatile private var playing = false
    @Volatile private var released = false

    private var worker: Thread? = null
    private var audioTrack: AudioTrack? = null

    fun setLevels(rain: Float, waves: Float, wind: Float, hum: Float) {
        targetRain = rain.coerceIn(0f, 1f)
        targetWaves = waves.coerceIn(0f, 1f)
        targetWind = wind.coerceIn(0f, 1f)
        targetHum = hum.coerceIn(0f, 1f)
    }

    fun setFadeFactor(factor: Float) {
        fadeFactor = factor.coerceIn(0f, 1f)
    }

    fun setPlaying(enabled: Boolean) {
        if (released) return
        playing = enabled
        targetMaster = if (enabled) 0.85f else 0.0f
        if (enabled && worker == null) {
            startThread()
        }
    }

    fun release() {
        released = true
        playing = false
        targetMaster = 0f
        val t = worker
        worker = null
        t?.interrupt()
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
    }

    private fun startThread() {
        worker = Thread({
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuf, CHUNK_SAMPLES * 4)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                worker = null
                return@Thread
            }

            audioTrack = track
            try {
                track.play()
            } catch (_: Throwable) {
                track.release()
                audioTrack = null
                worker = null
                return@Thread
            }

            val pcm = ShortArray(CHUNK_SAMPLES)
            val rng = Random(System.nanoTime())

            // Pink noise state (Paul Kellet filter)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var b3 = 0.0
            var b4 = 0.0
            var b5 = 0.0
            var b6 = 0.0

            // Filter states
            var rainLp = 0.0
            var brown = 0.0
            var waveLp = 0.0
            var windLp = 0.0
            var windHp = 0.0

            // Slow LFO & harmonic phases
            var waveLfoPhase = 0.0
            var windLfoPhase = 0.0
            var p110 = 0.0
            var p165 = 0.0
            var p220 = 0.0

            val waveLfoInc = TWO_PI * 0.11 / SAMPLE_RATE
            val windLfoInc = TWO_PI * 0.08 / SAMPLE_RATE
            val inc110 = TWO_PI * 110.0 / SAMPLE_RATE
            val inc165 = TWO_PI * 164.81 / SAMPLE_RATE
            val inc220 = TWO_PI * 220.0 / SAMPLE_RATE

            // Smoothed gains
            var gRain = targetRain
            var gWaves = targetWaves
            var gWind = targetWind
            var gHum = targetHum
            var gMaster = 0.0f
            val smooth = 0.0012f
            val masterSmooth = 0.00025f

            while (!released && !Thread.currentThread().isInterrupted) {
                for (i in 0 until CHUNK_SAMPLES) {
                    val white = rng.nextDouble() * 2.0 - 1.0

                    // Pink noise core
                    b0 = 0.99886 * b0 + white * 0.0555179
                    b1 = 0.99332 * b1 + white * 0.0750759
                    b2 = 0.96900 * b2 + white * 0.1538520
                    b3 = 0.86650 * b3 + white * 0.3104856
                    b4 = 0.55000 * b4 + white * 0.5329522
                    b5 = -0.7616 * b5 - white * 0.0168980
                    val pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.065
                    b6 = white * 0.115926

                    // 1. Soft rain (warmly low-passed pink noise)
                    rainLp += (pink - rainLp) * 0.30
                    val rainSample = rainLp * 0.95

                    // 2. Distant waves (brown noise with slow ocean swell LFO)
                    brown = (brown + 0.024 * white) / 1.024
                    waveLp += (brown * 2.4 - waveLp) * 0.095
                    val swell = 0.58 + 0.32 * sin(waveLfoPhase)
                    val waveSample = waveLp * swell
                    waveLfoPhase += waveLfoInc
                    if (waveLfoPhase > TWO_PI) waveLfoPhase -= TWO_PI

                    // 3. Cedar wind (gentle sweeping bandpass approximation)
                    val windCut = 0.045 + 0.032 * (0.5 + 0.5 * cos(windLfoPhase))
                    windLp += (pink - windLp) * windCut
                    windHp += (windLp - windHp) * 0.015
                    val windSample = (windLp - windHp) * 2.0
                    windLfoPhase += windLfoInc
                    if (windLfoPhase > TWO_PI) windLfoPhase -= TWO_PI

                    // 4. Warm harmonic room hum
                    val humSample = (
                        sin(p110) * 0.095 +
                            sin(p165) * 0.045 +
                            sin(p220) * 0.025
                        )
                    p110 += inc110; if (p110 > TWO_PI) p110 -= TWO_PI
                    p165 += inc165; if (p165 > TWO_PI) p165 -= TWO_PI
                    p220 += inc220; if (p220 > TWO_PI) p220 -= TWO_PI

                    // Exponential gain smoothing
                    gRain += (targetRain - gRain) * smooth
                    gWaves += (targetWaves - gWaves) * smooth
                    gWind += (targetWind - gWind) * smooth
                    gHum += (targetHum - gHum) * smooth
                    val destMaster = targetMaster * fadeFactor
                    gMaster += (destMaster - gMaster) * masterSmooth

                    val mixed = (
                        rainSample * gRain * 0.58 +
                            waveSample * gWaves * 0.68 +
                            windSample * gWind * 0.62 +
                            humSample * gHum * 0.80
                        ) * gMaster

                    val clamped = mixed.coerceIn(-0.95, 0.95)
                    pcm[i] = (clamped * 32767.0).toInt().toShort()
                }

                // Avoid busy-spinning when completely muted and paused
                if (!playing && gMaster < 0.0005f) {
                    try {
                        Thread.sleep(60)
                    } catch (_: InterruptedException) {
                        break
                    }
                    continue
                }

                try {
                    track.write(pcm, 0, CHUNK_SAMPLES)
                } catch (_: Throwable) {
                    break
                }
            }

            try {
                track.pause()
                track.flush()
                track.release()
            } catch (_: Throwable) {
            }
            if (audioTrack === track) audioTrack = null
            worker = null
        }, "LullAmbientAudio").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY + 2
            start()
        }
    }
}
