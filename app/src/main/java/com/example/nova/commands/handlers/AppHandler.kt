package com.example.nova.commands.handlers

import com.example.nova.commands.NovaDeps
import com.example.nova.managers.AppLauncher

object AppHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (input.contains("open it again")) {

            val last =
                d.getLastOpenedApp()

            if (last.isNotEmpty()) {

                val apps =
                    d.getApps()

                apps[last]?.let {

                    d.openApp(it)

                    status("Opening $last")
                    speak("Opening $last")

                }
            }

            return true
        }

        if (input.startsWith("open ")) {

            val query =
                input.removePrefix("open ").trim()

            val apps =
                d.getApps()

            val best =
                apps.entries
                    .map {
                        it to AppLauncher.scoreMatch(
                            query,
                            it.key
                        )
                    }
                    .maxByOrNull {
                        it.second
                    }

            if (best != null && best.second > 0) {

                d.openApp(best.first.value)

                d.setLastOpenedApp(best.first.key)

                status("Opening ${best.first.key}")
                speak("Opening ${best.first.key}")

            } else {

                status("App not found")
                speak("App not found")

            }

            return true
        }

        return false
    }
}