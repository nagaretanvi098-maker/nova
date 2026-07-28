package com.example.nova.speech

import android.content.Context
import java.util.concurrent.ConcurrentLinkedQueue

enum class SpeechPriority {
    LOW,
    MEDIUM,
    HIGH,
    INTERRUPT
}

object NovaSpeechController {

    private val queue = ConcurrentLinkedQueue<Pair<String, SpeechPriority>>()

    private var isSpeaking = false

    fun speak(
        context: Context,
        text: String,
        priority: SpeechPriority = SpeechPriority.MEDIUM
    ) {

        if (text.isBlank()) return

        if (priority == SpeechPriority.INTERRUPT) {
            queue.clear()
            NovaTTS.stop()
            isSpeaking = false
        }

        if (isSpeaking && priority == SpeechPriority.LOW) {
            queue.add(text to priority)
            return
        }

        if (isSpeaking && priority == SpeechPriority.HIGH) {
            NovaTTS.stop()
            isSpeaking = false
        }

        speakNow(context, text)
    }

    private fun speakNow(context: Context, text: String) {

        isSpeaking = true

        NovaTTS.speak(text) {
            isSpeaking = false
            flushQueue(context)
        }
    }

    private fun flushQueue(context: Context) {

        val next = queue.poll() ?: return
        speak(context, next.first, next.second)
    }

    fun stop() {
        queue.clear()
        NovaTTS.stop()
        isSpeaking = false
    }
}