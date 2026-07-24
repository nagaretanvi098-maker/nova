package com.example.nova

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log


class WakeWordService : Service() {


    private var speechRecognizer: SpeechRecognizer? = null

    private lateinit var recognizerIntent: Intent


    private var running = false
    private var isListening = false

    private val restartReceiver =
        object : BroadcastReceiver() {

            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {

                startListening()

            }
        }



    override fun onCreate() {
        super.onCreate()


        startForegroundNotification()


        setupRecognizer()


        running = true


        startListening()


        Log.d(
            "NOVA_WAKE",
            "Service Started"
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            registerReceiver(
                restartReceiver,
                IntentFilter("com.example.nova.RESTART_WAKE"),
                Context.RECEIVER_NOT_EXPORTED
            )

        } else {

            registerReceiver(
                restartReceiver,
                IntentFilter("com.example.nova.RESTART_WAKE")
            )
        }
    }



    // =========================
    // SETUP SPEECH RECOGNIZER
    // =========================

    private fun setupRecognizer() {


        if (speechRecognizer == null) {

            speechRecognizer =
                SpeechRecognizer.createSpeechRecognizer(this)

        }


        recognizerIntent =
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



        speechRecognizer?.setRecognitionListener(

            object : RecognitionListener {


                override fun onReadyForSpeech(
                    params: Bundle?
                ) {
                    sendBroadcast(
                        Intent("NOVA_STATE_LISTENING")
                    )

                    Log.d(
                        "NOVA_WAKE",
                        "Listening..."
                    )

                }



                override fun onBeginningOfSpeech() {}



                override fun onRmsChanged(
                    rmsdB: Float
                ) {}



                override fun onBufferReceived(
                    buffer: ByteArray?
                ) {}



                override fun onEndOfSpeech() {

                    isListening = false

                }



                override fun onPartialResults(
                    partialResults: Bundle?
                ) {}



                override fun onEvent(
                    eventType: Int,
                    params: Bundle?
                ) {}





                override fun onResults(
                    results: Bundle?
                ) {


                    isListening = false



                    val text = results
                        ?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        ?.firstOrNull()
                        ?.lowercase()



                    Log.d(
                        "NOVA_WAKE",
                        "heard: $text"
                    )

                    if (text != null && text.contains("nova")) {

                        Log.d(
                            "NOVA_WAKE",
                            "WAKE WORD DETECTED"
                        )

                        sendBroadcast(
                            Intent("NOVA_STATE_THINKING")
                        )

                        isListening = false

                        try {
                            speechRecognizer?.cancel()
                        } catch (_: Exception) {}

                        sendBroadcast(
                            Intent("com.example.nova.NOVA_WAKE_TRIGGER")
                        )

                        Log.d(
                            "NOVA_WAKE",
                            "Command handoff sent"
                        )

                    } else {

                        restartSafe()
                    }


                }

                override fun onError(
                    error: Int
                ) {


                    isListening = false



                    Log.e(
                        "NOVA_WAKE",
                        "error: $error"
                    )



                    restartSafe()

                }

            }

        )

    }
    // =========================
    // START LISTENING
    // =========================

    private fun startListening() {


        if (
            !running ||
            isListening
        ) return



        try {


            speechRecognizer
                ?.startListening(
                    recognizerIntent
                )



            isListening = true



        } catch (e: Exception) {


            Log.e(
                "NOVA_WAKE",
                "start failed: ${e.message}"
            )


            restartSafe()

        }

    }
    // =========================
    // SAFE RESTART
    // =========================

    private fun restartSafe() {


        Handler(
            Looper.getMainLooper()
        )
            .postDelayed({


                if (!running)
                    return@postDelayed



                try {

                    speechRecognizer
                        ?.cancel()


                    speechRecognizer
                        ?.destroy()


                } catch (_: Exception) {}





                speechRecognizer = null



                setupRecognizer()



                Handler(
                    Looper.getMainLooper()
                )
                    .postDelayed({


                        startListening()



                    },500)



            },1000)

    }
    // =========================
    // FOREGROUND SERVICE
    // =========================

    private fun startForegroundNotification() {


        val channelId =
            "nova_wake"



        if (
            Build.VERSION.SDK_INT >= 26
        ) {


            val channel =
                NotificationChannel(

                    channelId,

                    "Nova Wake",

                    NotificationManager.IMPORTANCE_LOW

                )


            getSystemService(
                NotificationManager::class.java
            )
                .createNotificationChannel(
                    channel
                )

        }

        val notification =
            Notification.Builder(
                this,
                channelId
            )
                .setContentTitle(
                    "Nova Active"
                )
                .setContentText(
                    "Listening for Nova"
                )
                .setSmallIcon(
                    android.R.drawable.ic_btn_speak_now
                )
                .build()



        startForeground(
            1002,
            notification
        )

    }

    // =========================
    // CLEANUP
    // =========================

    override fun onDestroy() {


        running = false

        try {
            unregisterReceiver(restartReceiver)
        } catch (_: Exception) {}

        try {

            speechRecognizer
                ?.destroy()

        } catch (_: Exception) {}

        speechRecognizer = null

        super.onDestroy()

    }





    override fun onBind(
        intent: Intent?
    ): IBinder? {

        return null

    }

}