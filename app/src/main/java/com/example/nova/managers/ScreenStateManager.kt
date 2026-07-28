package com.example.nova.managers

import android.content.Context
import android.os.PowerManager

object ScreenStateManager {

    fun shouldSpeakNotifications(
        context: Context
    ): Boolean {

        val powerManager =
            context.getSystemService(
                Context.POWER_SERVICE
            ) as PowerManager

        // Speak ONLY when screen OFF
        return !powerManager.isInteractive
    }
}