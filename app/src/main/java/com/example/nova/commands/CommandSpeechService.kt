package com.example.nova.commands

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

object CommandSpeechService {


    private var recognizer: SpeechRecognizer? = null


    fun listen(
        context: Context,
        onCommand: (String) -> Unit
    ) {


        try {
            recognizer?.destroy()
        } catch (_: Exception) {}


        recognizer =
            SpeechRecognizer.createSpeechRecognizer(
                context
            )


        val intent =
            Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "en-US"
                )

                putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    false
                )
            }


        recognizer?.setRecognitionListener(

            object : RecognitionListener {


                override fun onResults(results: Bundle?) {


                    val command =
                        results
                            ?.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            )
                            ?.firstOrNull()


                    Log.d(
                        "NOVA_COMMAND",
                        "Heard command: $command"
                    )


                    if (!command.isNullOrBlank()) {

                        onCommand(command)

                    }


                    destroy()

                }



                override fun onError(error: Int) {

                    Log.e(
                        "NOVA_COMMAND",
                        "Error: $error"
                    )

                    destroy()
                }


                override fun onReadyForSpeech(
                    params: Bundle?
                ) {}

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(
                    rmsdB: Float
                ) {}

                override fun onBufferReceived(
                    buffer: ByteArray?
                ) {}

                override fun onEndOfSpeech() {}

                override fun onPartialResults(
                    partialResults: Bundle?
                ) {}

                override fun onEvent(
                    eventType: Int,
                    params: Bundle?
                ) {}

            }
        )


        recognizer?.startListening(intent)

    }



    private fun destroy() {

        try {

            recognizer?.destroy()

        } catch (_: Exception) {}


        recognizer = null
    }
}