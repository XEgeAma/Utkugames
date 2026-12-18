package com.example.sokakhikayesi

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Sesli anlatım.
 * - Öncelik: res/raw/<sahne_id>.ogg (veya .mp3) varsa onu çalar (gerçek seslendirme için).
 * - Yoksa cihazın Türkçe konuşma motoruyla (TextToSpeech) metni okur.
 */
class Voice(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready = false
    private var pendingId = ""
    private var pendingText: String? = null
    private var player: MediaPlayer? = null

    var enabled = true

    override fun onInit(status: Int) {
        val engine = tts ?: return
        if (status == TextToSpeech.SUCCESS) {
            val result = engine.setLanguage(Locale("tr", "TR"))
            ready = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
        }
        val text = pendingText
        pendingText = null
        if (ready && text != null) {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, pendingId)
        }
    }

    fun speak(sceneId: String, text: String) {
        stop()
        if (!enabled) return

        val resId = appContext.resources.getIdentifier(sceneId, "raw", appContext.packageName)
        if (resId != 0) {
            player = MediaPlayer.create(appContext, resId)?.also { it.start() }
            return
        }

        if (ready) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, sceneId)
        } else {
            // TTS henüz hazır değilse, hazır olunca okunmak üzere beklet.
            pendingId = sceneId
            pendingText = text
        }
    }

    fun stop() {
        pendingText = null
        tts?.stop()
        player?.release()
        player = null
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
