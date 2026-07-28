package com.example.nova.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

object NovaTTS {

    private var tts: TextToSpeech? = null

    fun init(context: Context) {

        if (tts != null) return

        tts = TextToSpeech(context) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {

        val engine = tts ?: return

        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {

                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    onDone?.invoke()
                }

                override fun onError(utteranceId: String?) {}
            }
        )

        engine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "nova_${System.currentTimeMillis()}"
        )
    }

    fun stop() {
        tts?.stop()
    }
}