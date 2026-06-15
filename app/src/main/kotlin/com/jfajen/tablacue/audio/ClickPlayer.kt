package com.jfajen.tablacue.audio

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Plays click sounds using ToneGenerator.
 */
class ClickPlayer {
    private var toneGenerator: ToneGenerator? = null

    /**
     * Initializes the tone generator.
     * Call this when starting performance mode.
     */
    fun init() {
        release() // Release any existing generator
        toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    }

    /**
     * Plays a short click sound.
     */
    fun playClick() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
    }

    /**
     * Releases the tone generator resources.
     * Call this when exiting performance mode.
     */
    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
