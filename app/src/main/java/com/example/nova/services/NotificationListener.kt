package com.example.nova.services

import android.app.KeyguardManager
import android.os.PowerManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.nova.speech.NovaTTS
import com.example.nova.managers.ScreenStateManager

class NotificationListener : NotificationListenerService() {

    private val seenMessages = mutableSetOf<String>()

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        // Only WhatsApp
        if (sbn.packageName != "com.whatsapp") return

        val extras = sbn.notification.extras

        val title =
            extras.getCharSequence("android.title")
                ?.toString()
                ?: return

        val text =
            extras.getCharSequence("android.text")
                ?.toString()
                ?: return

        if (text.isBlank()) return

        val cleanTitle = cleanName(title)
        val cleanText = text.trim()

        val lowerText = cleanText.lowercase()

        val message = when {

            // Sticker
            lowerText == "sticker" ->
                "$cleanTitle sent a sticker"

            // Photo
            lowerText.contains("photo") ->
                "$cleanTitle sent a photo"

            // Video
            lowerText.contains("video") ->
                "$cleanTitle sent a video"

            // Voice note
            lowerText.contains("voice message") ->
                "$cleanTitle sent a voice message"

            // GIF
            lowerText.contains("gif") ->
                "$cleanTitle sent a GIF"

            // Document
            lowerText.contains("document") ->
                "$cleanTitle sent a document"

            // YouTube
            lowerText.contains("youtube.com") ||
                    lowerText.contains("youtu.be") ->
                "$cleanTitle sent a YouTube link"

            // Instagram
            lowerText.contains("instagram.com") ->
                "$cleanTitle sent an Instagram link"

            // Spotify
            lowerText.contains("spotify.com") ->
                "$cleanTitle sent a Spotify link"

            // ChatGPT
            lowerText.contains("chatgpt.com") ||
                    lowerText.contains("openai.com") ->
                "$cleanTitle sent a ChatGPT link"

            // Generic link
            lowerText.contains("http://") ||
                    lowerText.contains("https://") ||
                    lowerText.contains("www.") ->
                "$cleanTitle sent a link"

            // Normal text
            else ->
                "$cleanTitle says $cleanText"
        }

        // Prevent duplicate reads
        if (seenMessages.contains(message)) return

        seenMessages.add(message)

        if (seenMessages.size > 100) {
            seenMessages.clear()
        }

        Log.d(
            "NOVA",
            "Speaking: $message"
        )

        // Don't speak while user is using phone
        val powerManager =
            applicationContext.getSystemService(
                POWER_SERVICE
            ) as PowerManager

        val keyguardManager =
            applicationContext.getSystemService(
                KEYGUARD_SERVICE
            ) as KeyguardManager

        Log.d(
            "NOVA_SCREEN",
            "interactive=${powerManager.isInteractive}"
        )

        Log.d(
            "NOVA_SCREEN",
            "locked=${keyguardManager.isKeyguardLocked}"
        )

        Log.d(
            "NOVA_SCREEN",
            "shouldSpeak=${
                ScreenStateManager.shouldSpeakNotifications(
                    applicationContext
                )
            }"
        )
        if (
            !ScreenStateManager.shouldSpeakNotifications(
                applicationContext
            )
        ) {
            return
        }

        NovaTTS.speak(
            message
        )
    }

    override fun onListenerConnected() {
        super.onListenerConnected()

        Log.d(
            "NOVA",
            "Notification Listener CONNECTED"
        )
    }

    private fun cleanName(input: String): String {

        return input

            // Remove emojis/symbols
            .replace(
                Regex("[^\\p{L}\\p{N}\\s]"),
                ""
            )

            // Remove extra spaces
            .replace(
                Regex("\\s+"),
                " "
            )

            .trim()

            // MATASHREE -> Matashree
            .lowercase()
            .replaceFirstChar {
                it.uppercase()
            }
    }
}