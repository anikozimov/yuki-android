package uz.yuki.companion.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import uz.yuki.companion.core.preferences.UserSettings
import java.util.Locale

class YukiAudioManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var settings = UserSettings()
    private var lipSyncListener: ((Float) -> Unit)? = null

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45)
    }.getOrNull()

    init {
        tts = runCatching { TextToSpeech(context.applicationContext, this) }.getOrNull()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val uzLocale = Locale("uz", "UZ")
            val res = tts?.setLanguage(uzLocale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.getDefault()
            }
            tts?.setPitch(1.18f)
            tts?.setSpeechRate(1.02f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    lipSyncListener?.invoke(0.65f)
                }

                override fun onDone(utteranceId: String?) {
                    lipSyncListener?.invoke(0f)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    lipSyncListener?.invoke(0f)
                }
            })
            ttsReady = true
        }
    }

    fun updateSettings(newSettings: UserSettings) {
        settings = newSettings
        if (newSettings.audioMuted) {
            tts?.stop()
            lipSyncListener?.invoke(0f)
        }
    }

    fun setLipSyncListener(listener: (Float) -> Unit) {
        lipSyncListener = listener
    }

    fun playTouchSfx() {
        if (settings.audioMuted || settings.sfxVolume <= 0.05f) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
        }
    }

    fun playNotificationSfx() {
        if (settings.audioMuted || settings.sfxVolume <= 0.05f) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 85)
        }
    }

    fun speak(text: String) {
        if (settings.audioMuted || !settings.ttsEnabled || !ttsReady) return
        runCatching {
            val params = android.os.Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.ttsVolume)
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "yuki_tts_${System.currentTimeMillis()}")
        }
    }

    fun release() {
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        runCatching { toneGenerator?.release() }
        tts = null
        toneGenerator = null
    }
}
