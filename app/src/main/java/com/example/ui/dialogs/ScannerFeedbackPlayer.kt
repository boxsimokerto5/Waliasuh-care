package com.example.ui.dialogs

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Plays crisp, low-latency scan confirmation tones using Android's built-in
 * ToneGenerator while respecting the device ringer mode (silent/vibrate stays quiet).
 */
class ScannerFeedbackPlayer(context: Context) {
    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Volatile
    private var toneGenerator: ToneGenerator? = null

    @Volatile
    private var released = false

    private fun getOrCreateGenerator(): ToneGenerator? {
        if (released) return null
        toneGenerator?.let { return it }
        return synchronized(this) {
            if (released) return null
            toneGenerator ?: runCatching {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
            }.getOrNull()?.also { toneGenerator = it }
        }
    }

    private fun canPlaySound(): Boolean {
        val am = audioManager ?: return false
        return runCatching {
            am.ringerMode == AudioManager.RINGER_MODE_NORMAL
        }.getOrDefault(false)
    }

    fun playDetectedTick() {
        if (!canPlaySound()) return
        runCatching {
            getOrCreateGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
        }
    }

    fun playBeep(status: ScannerFeedbackStatus) {
        if (!canPlaySound()) return
        val (tone, durationMs) = when (status) {
            ScannerFeedbackStatus.SUCCESS -> ToneGenerator.TONE_PROP_BEEP to 90
            ScannerFeedbackStatus.WARNING -> ToneGenerator.TONE_PROP_ACK to 110
            ScannerFeedbackStatus.ERROR -> ToneGenerator.TONE_PROP_NACK to 140
        }
        runCatching {
            getOrCreateGenerator()?.startTone(tone, durationMs)
        }
    }

    fun release() {
        released = true
        synchronized(this) {
            runCatching { toneGenerator?.release() }
            toneGenerator = null
        }
    }
}
