package com.dev.linguafree.core

import android.media.AudioManager
import android.media.ToneGenerator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundEffectHelper @Inject constructor() {
    private val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 80)

    fun playSuccess() {
        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 200)
    }

    fun playError() {
        toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 300)
    }
}
