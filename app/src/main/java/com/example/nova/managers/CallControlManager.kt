package com.example.nova.managers

import android.content.Context
import android.media.AudioManager

object CallControlManager {

    fun silenceRinger(context: Context): Boolean {

        return try {

            val audioManager =
                context.getSystemService(Context.AUDIO_SERVICE)
                        as AudioManager

            audioManager.adjustStreamVolume(
                AudioManager.STREAM_RING,
                AudioManager.ADJUST_MUTE,
                0
            )

            true

        } catch (e: Exception) {

            false

        }
    }
}