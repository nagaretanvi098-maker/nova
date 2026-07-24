package com.example.nova

import android.content.Context
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.content.Intent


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

            object : android.speech.RecognitionListener {


                override fun onResults(results: android.os.Bundle?) {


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
                    params: android.os.Bundle?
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
                    partialResults: android.os.Bundle?
                ) {}

                override fun onEvent(
                    eventType: Int,
                    params: android.os.Bundle?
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