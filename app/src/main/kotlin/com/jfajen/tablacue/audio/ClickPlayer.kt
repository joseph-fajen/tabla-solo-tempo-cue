package com.jfajen.tablacue.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Plays a synthetic clave-like click using AudioTrack.
 * Generates a short percussive transient with sharp attack and fast decay.
 */
class ClickPlayer {
    private var audioTrack: AudioTrack? = null
    private var clickSamples: ShortArray? = null

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val DURATION_MS = 35  // Longer for hollow resonance
        private const val NUM_SAMPLES = SAMPLE_RATE * DURATION_MS / 1000

        // Frequencies for hollow log character (raised one octave for brightness)
        private const val BODY_HZ = 360.0          // Chamber resonance (was 180)
        private const val FUNDAMENTAL_HZ = 840.0   // Hollow wood tone (was 420)
        private const val ATTACK_HZ = 1400.0       // Stick impact brightness
        private const val HIGH_CLICK_HZ = 3200.0   // High frequency click layer
    }

    /**
     * Initializes the AudioTrack and generates the click samples.
     */
    fun init() {
        release()
        clickSamples = generateClickSamples()

        val bufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(NUM_SAMPLES * 2)

        audioTrack = AudioTrack.Builder()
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack?.write(clickSamples!!, 0, NUM_SAMPLES)
    }

    /**
     * Generates a hollow log percussion sound.
     * Deep resonant body with sharp stick attack.
     */
    private fun generateClickSamples(): ShortArray {
        val samples = ShortArray(NUM_SAMPLES)
        val random = Random(42)  // Fixed seed for consistent sound

        for (i in 0 until NUM_SAMPLES) {
            val t = i.toDouble() / SAMPLE_RATE

            // Body resonance - slower decay for hollow ring
            val bodyEnvelope = exp(-t * 80.0)
            val body = sin(2 * Math.PI * BODY_HZ * t) * 0.5 * bodyEnvelope

            // Main hollow tone - medium decay
            val hollowEnvelope = exp(-t * 120.0)
            val hollow = sin(2 * Math.PI * FUNDAMENTAL_HZ * t) * hollowEnvelope

            // Attack transient - fast decay for the "stick hit"
            val attackEnvelope = exp(-t * 500.0)
            val attack = sin(2 * Math.PI * ATTACK_HZ * t) * 0.45 * attackEnvelope

            // High click layer - very fast decay for crisp top end (boosted)
            val highClickEnvelope = exp(-t * 600.0)
            val highClick = sin(2 * Math.PI * HIGH_CLICK_HZ * t) * 0.4 * highClickEnvelope

            // Brief noise burst for initial impact (brighter)
            val noiseEnvelope = exp(-t * 500.0)
            val noise = (random.nextDouble() * 2 - 1) * 0.25 * noiseEnvelope

            // Mix all components
            val sample = body + hollow + attack + highClick + noise

            // Scale to 16-bit range (leave headroom)
            samples[i] = (sample * 24000).toInt().coerceIn(-32768, 32767).toShort()
        }

        return samples
    }

    /**
     * Plays the click sound.
     */
    fun playClick() {
        audioTrack?.let { track ->
            // Rewind to start and play
            track.stop()
            track.reloadStaticData()
            track.play()
        }
    }

    /**
     * Releases AudioTrack resources.
     */
    fun release() {
        audioTrack?.release()
        audioTrack = null
        clickSamples = null
    }
}
