package com.example.nova.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import com.example.nova.speech.NovaTTS
import com.example.nova.managers.ContactManager

class CallAnnouncementReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED)
            return

        val state = intent.getStringExtra(
            TelephonyManager.EXTRA_STATE
        ) ?: return

        if (state != TelephonyManager.EXTRA_STATE_RINGING)
            return

        val number = intent.getStringExtra(
            TelephonyManager.EXTRA_INCOMING_NUMBER
        )

        Log.d("NOVA_CALL", "Incoming Number = $number")

        val message = if (!number.isNullOrBlank()) {

            val contactName =
                ContactManager.findContactName(
                    context,
                    number
                )

            if (contactName != null)
                "Call from $contactName"
            else
                "Call from unknown number"

        } else {

            "Incoming call"

        }

        Log.d("NOVA_CALL", message)

        NovaTTS.speak(message)
    }
}