package com.tavsanorman.game
import android.media.AudioManager
import android.media.ToneGenerator
class SoundFX {
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    fun jump() { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 90) }
    fun collect() { tone.startTone(ToneGenerator.TONE_PROP_ACK, 110) }
    fun hit() { tone.startTone(ToneGenerator.TONE_PROP_NACK, 160) }
    fun win() { tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260) }
    fun release() { tone.release() }
}
