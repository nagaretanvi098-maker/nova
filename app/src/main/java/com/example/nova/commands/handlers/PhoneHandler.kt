package com.example.nova.commands.handlers

import com.example.nova.commands.NovaDeps
import com.example.nova.managers.CallManager
import com.example.nova.managers.ContactManager

object PhoneHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (!input.startsWith("call "))
            return false

        val name =
            input.removePrefix("call ").trim()

        val number =
            ContactManager.findContactNumber(
                d.context,
                name
            )

        if (number != null) {

            CallManager.callNumber(
                d.context,
                number
            )

            status("Calling $name")
            speak("Calling $name")

        } else {

            status("Contact not found")
            speak("Contact not found")

        }

        return true
    }
}