package com.example.nova.commands.handlers

import androidx.core.content.edit
import com.example.nova.commands.NovaDeps

object MemoryHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (input.startsWith("remember")) {

            val note =
                input.removePrefix("remember").trim()

            d.notes.add(note)

            d.prefs.edit {
                putStringSet(
                    "notes",
                    d.notes.toSet()
                )
            }

            status("Saved")
            speak("Saved")

            return true
        }

        if (input.contains("what do you remember")) {

            if (d.notes.isEmpty()) {

                status("Nothing remembered")
                speak("Nothing remembered")

            } else {

                status(d.notes.joinToString("\n"))
                speak("I remember ${d.notes.size} things")

            }

            return true
        }

        return false
    }
}