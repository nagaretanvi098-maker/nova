package com.example.nova.services

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.nova.speech.NovaSpeechController
import com.example.nova.storage.SecurePrefs
import com.example.nova.speech.SpeechPriority

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val message =
            intent.getStringExtra("message")
                ?: "Reminder"

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        val channelId = "nova_reminders"

        val channel = NotificationChannel(
            channelId,
            "Nova Reminders",
            NotificationManager.IMPORTANCE_HIGH
        )

        manager.createNotificationChannel(channel)

        val notification =
            NotificationCompat.Builder(
                context,
                channelId
            )
                .setContentTitle("Nova Reminder")
                .setContentText(message)
                .setSmallIcon(
                    R.drawable.ic_dialog_info
                )
                .build()

        manager.notify(
            System.currentTimeMillis().toInt(),
            notification
        )

        val prefs = SecurePrefs.get(context)

        val voiceEnabled =
            prefs.getBoolean(
                "voice_reminders",
                true
            )

        if (voiceEnabled) {

            NovaSpeechController.speak(
                context,
                "Nova reminder. $message",
                SpeechPriority.MEDIUM
            )
        }
        }
    }