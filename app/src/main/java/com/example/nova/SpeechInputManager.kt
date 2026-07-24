package com.example.nova

import android.content.Context
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

object SpeechInputManager {

    private var recognizer: SpeechRecognizer? = null
    private var listening = false

    fun startListening(
        context: Context,
        onResult: (String) -> Unit
    ) {

        if (listening) return

        if(recognizer == null) {

            recognizer =
                SpeechRecognizer.createSpeechRecognizer(
                    context.applicationContext
                )
        }

        val intent = SpeechManager.getIntent()

        recognizer?.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                listening = false
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onResults(results: Bundle?) {

                listening = false

                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.lowercase()

                Log.d("SPEECH", "heard: $text")

                if (!text.isNullOrBlank()) {
                    onResult(text)
                }
            }

            override fun onError(error: Int) {

                listening = false
                Log.e("SPEECH", "error: $error")

            }
        })

        try {
            recognizer?.startListening(intent)
            listening = true
        } catch (e: Exception) {
            Log.e("SPEECH", "start failed: ${e.message}")
        }
    }

    private fun restart(
        context: Context,
        onResult: (String) -> Unit
    ) {

        android.os.Handler(android.os.Looper.getMainLooper())
            .postDelayed({

                try {
                    recognizer?.cancel()
                } catch (_: Exception) {}

                startListening(context, onResult)

            }, 800)
    }

    fun isListening(): Boolean {
        return listening
    }

    fun stop() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {}

        recognizer = null
        listening = false
    }
}