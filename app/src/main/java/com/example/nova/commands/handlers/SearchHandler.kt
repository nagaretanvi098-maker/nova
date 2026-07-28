package com.example.nova.commands.handlers

import com.example.nova.commands.NovaDeps

object SearchHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (
            input.startsWith("search") ||
            input.startsWith("google") ||
            input.startsWith("find") ||
            input.startsWith("look up")
        ) {

            val query = input
                .replace("search", "")
                .replace("google", "")
                .replace("find", "")
                .replace("look up", "")
                .trim()

            status("Searching $query")
            speak("Searching $query")

            d.searchWeb(query)

            return true
        }

        return false
    }
}