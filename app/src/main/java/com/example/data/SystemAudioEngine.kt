package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline procedural PCM audio synthesizer for System UI clicks,
 * quest chimes, timer ticks, penalty pulses, level-up arpeggios,
 * and the dramatic "Arise" intro sequence.
 *
 * CUSTOM AUDIO DROP-IN:
 * To use your own recorded "Arise" MP3/WAV/OGG file, place it at:
 *   app/src/main/res/raw/arise.mp3
 * It will automatically play instead of the built-in TTS + sub-bass synth fallback.
 */
class SystemAudioEngine(private val appContext: Context? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    private var ttsReady = false
    private var tts: TextToSpeech? = null

    init {
        appContext?.let { ctx ->
            runCatching {
                tts = TextToSpeech(ctx.applicationContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.US
                        ttsReady = true
                    }
                }
            }
        }
    }

    /**
     * Plays the dramatic "Arise" sound:
     * 1. Attempts to play res/raw/arise.* if bundled.
     * 2. Always layers (or falls back to) a cinematic sub-bass boom + rising cyan shimmer chord
     *    alongside a deep low-pitched TextToSpeech "Arise" call.
     */
    fun playArise(enabled: Boolean) {
        if (!enabled) return
        val ctx = appContext
        val rawResId = ctx?.resources?.getIdentifier("arise", "raw", ctx.packageName) ?: 0
        if (ctx != null && rawResId != 0) {
            scope.launch(Dispatchers.Main) {
                runCatching {
                    val mp = MediaPlayer.create(ctx, rawResId)
                    mp?.setOnCompletionListener { it.release() }
                    mp?.start()
                }
            }
            return
        }

        // Layered sub-bass boom + electric-cyan shimmer synth
        playAriseSynth()

        // Deep dramatic TTS "Arise" fallback
        if (ttsReady) {
            scope.launch(Dispatchers.Main) {
                runCatching {
                    tts?.setPitch(0.58f)
                    tts?.setSpeechRate(0.68f)
                    tts?.speak("Arise", TextToSpeech.QUEUE_FLUSH, null, "arise_intro_utterance")
                }
            }
        }
    }

    private fun playAriseSynth() {
        scope.launch {
            runCatching {
                val durationMs = 1550
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val progress = i.toDouble() / totalSamples

                    // Sub-bass impact boom dropping 78Hz -> 34Hz
                    val bassFreq = 78.0 - 44.0 * progress.coerceAtMost(0.65)
                    val bassEnv = (1.0 - exp(-i / 180.0)) * exp(-t * 1.9)
                    val bass = sin(2.0 * PI * bassFreq * t) * bassEnv * 0.56

                    // Rising ethereal shimmer chord (D3 + A3 + F#4 rising gently)
                    val shimmerEnv = (1.0 - exp(-i / 2800.0)) * (1.0 - progress * 0.72)
                    val lift = 1.0 + 0.08 * progress
                    val shimmer = (
                        sin(2.0 * PI * 220.0 * lift * t) * 0.14 +
                            sin(2.0 * PI * 329.63 * lift * t) * 0.11 +
                            sin(2.0 * PI * 587.33 * lift * t) * 0.08
                        ) * shimmerEnv

                    val combined = (bass + shimmer).coerceIn(-0.95, 0.95)
                    buffer[i] = (combined * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer)
            }
        }
    }

    fun playClick(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(ToneStep(980.0, 42, 0.14)))
    }

    fun playTimerBeep(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(ToneStep(1180.0, 90, 0.22)))
    }

    fun playQuestComplete(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                ToneStep(523.25, 110, 0.24),
                ToneStep(659.25, 110, 0.26),
                ToneStep(783.99, 140, 0.28),
                ToneStep(1046.50, 260, 0.25)
            )
        )
    }

    fun playLevelUp(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                ToneStep(440.0, 95, 0.24),
                ToneStep(554.37, 95, 0.25),
                ToneStep(659.25, 95, 0.26),
                ToneStep(880.0, 120, 0.28),
                ToneStep(1108.73, 140, 0.26),
                ToneStep(1318.51, 340, 0.24)
            )
        )
    }

    fun playPurchase(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                ToneStep(783.99, 80, 0.22),
                ToneStep(1174.66, 200, 0.24)
            )
        )
    }

    fun playPenalty(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                ToneStep(190.0, 180, 0.30),
                ToneStep(0.0, 70, 0.0),
                ToneStep(155.0, 240, 0.32)
            )
        )
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }

    private data class ToneStep(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playNotes(steps: List<ToneStep>) {
        scope.launch {
            runCatching {
                val totalSamples = steps.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val buffer = ShortArray(totalSamples)
                var cursor = 0
                for (step in steps) {
                    val count = (sampleRate * step.durationMs) / 1000
                    for (i in 0 until count) {
                        val sampleVal = if (step.freqHz <= 0.0) {
                            0.0
                        } else {
                            val t = i.toDouble() / sampleRate
                            val progress = i.toDouble() / count.coerceAtLeast(1)
                            val env = (1.0 - exp(-i / 60.0)) * (1.0 - progress * 0.82)
                            (sin(2.0 * PI * step.freqHz * t) + 0.22 * sin(4.0 * PI * step.freqHz * t)) *
                                env * step.volume
                        }
                        buffer[cursor++] = (sampleVal * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                    }
                }
                playPcmBuffer(buffer)
            }
        }
    }

    private suspend fun playPcmBuffer(buffer: ShortArray) {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
        val sleepMs = (buffer.size * 1000L / sampleRate) + 160L
        delay(sleepMs)
        track.release()
    }
}
