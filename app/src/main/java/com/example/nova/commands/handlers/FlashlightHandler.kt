package com.example.nova.commands.handlers

import com.example.nova.commands.NovaDeps
import com.example.nova.managers.FlashlightManager

object FlashlightHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (
            input.contains("turn on flashlight") ||
            input.contains("flashlight on") ||
            input.contains("torch on")
        ) {

            FlashlightManager.turnOn(d.context)

            status("Flashlight On")
            speak("Turning on flashlight")

            return true
        }

        if (
            input.contains("turn off flashlight") ||
            input.contains("flashlight off") ||
            input.contains("torch off") ||
            input.contains("turn it off")
        ) {

            FlashlightManager.turnOff(d.context)

            status("Flashlight Off")
            speak("Turning off flashlight")

            return true
        }

        return false
    }
}