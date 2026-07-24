package com.example.nova

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

data class NovaDeps(
    val context: Context,
    val speak: (String) -> Unit,
    val setStatus: (String) -> Unit,
    val notes: MutableList<String>,
    val reminders: MutableList<String>,
    val prefs: SharedPreferences,
    val getApps: () -> Map<String, String>,
    val openApp: (String) -> Boolean,
    val searchWeb: (String) -> Unit,
    val getLastOpenedApp: () -> String,
    val setLastOpenedApp: (String) -> Unit
)


fun processCommand(inputRaw: String, d: NovaDeps) {

    val input =
        CommandNormalizer.normalize(inputRaw)

    fun status(msg: String) = d.setStatus(msg)
    fun speak(msg: String) = d.speak(msg)

    // ---------------- REMINDER TIMER ----------------
    if (
        input.startsWith("remind me to")
        && input.contains(" at ")
    ) {

        val task = input
            .substringAfter("remind me to")
            .substringBefore(" at ")
            .trim()

        val timeText = input
            .substringAfter(" at ")
            .trim()

        val regex =
            Regex("(\\d{1,2})(:(\\d{2}))?\\s*(am|pm|a.m.|p.m.)")

        val match =
            regex.find(timeText)

        if (match != null) {

            var hour =
                match.groupValues[1].toInt()

            val minute =
                match.groupValues[3]
                    .ifEmpty { "0" }
                    .toInt()

            val amPm =
                match.groupValues[4]

            if (
                (amPm == "pm" || amPm == "p.m.") &&
                hour != 12
            ) {
                hour += 12
            }

            if (
                (amPm == "am" || amPm == "a.m.") &&
                hour == 12
            ) {
                hour = 0
            }

            ReminderManager.scheduleReminderAtTime(
                d.context,
                task,
                hour,
                minute
            )

            d.reminders.add(
                "$task — $timeText"
            )

            d.prefs.edit {
                putStringSet(
                    "reminders",
                    d.reminders.toSet()
                )
            }

            status("Reminder set")

            speak(
                "Reminder set for $timeText"
            )

        } else {

            status("Invalid time")

            speak(
                "I couldn't understand the time"
            )
        }

        return
    }

    // ---------------- SAVE REMINDER ----------------
    if (input.startsWith("remind me to")) {

        val reminder = input.removePrefix("remind me to").trim()

        if (reminder.isNotEmpty()) {
            d.reminders.add(reminder)

            d.prefs.edit {
                putStringSet("reminders", d.reminders.toSet())
            }

            status("Reminder saved")
            speak("Saved reminder")
        }
        return
    }

    // ---------------- SHOW REMINDERS ----------------
    if (input.contains("show reminders")) {

        if (d.reminders.isEmpty()) {
            status("No reminders")
            speak("No reminders")
        } else {
            status(d.reminders.joinToString("\n"))
            speak("You have ${d.reminders.size} reminders")
        }
        return
    }

    // ---------------- SEARCH ----------------
    if (input.startsWith("search") ||
        input.startsWith("google") ||
        input.startsWith("look up") ||
        input.startsWith("find")
    ) {

        val query = input
            .replace("search", "")
            .replace("google", "")
            .replace("look up", "")
            .replace("find", "")
            .trim()

        if (query.isNotEmpty()) {
            status("Searching $query")
            speak("Searching $query")
            d.searchWeb(query)
        } else {
            status("Missing query")
            speak("What should I search?")
        }
        return
    }

    // ---------------- MEMORY ----------------
    if (input.startsWith("remember")) {

        val note = input.removePrefix("remember").trim()

        if (note.isNotEmpty()) {
            d.notes.add(note)

            d.prefs.edit {
                putStringSet("notes", d.notes.toSet())
            }

            status("Saved")
            speak("Saved")
        }
        return
    }

    // ---------------- RECALL ----------------
    if (input.contains("what do you remember")) {

        if (d.notes.isEmpty()) {
            status("Empty")
            speak("Nothing remembered")
        } else {
            status(d.notes.joinToString("\n"))
            speak("I remember ${d.notes.size} things")
        }
        return
    }

    // ---------------- CALL CONTACT ----------------

    if (input.startsWith("call ")) {

        val contactName =
            input.removePrefix("call ")
                .trim()

        val number =
            ContactManager.findContactNumber(
                d.context,
                contactName
            )

        if (number != null) {

            val success =
                CallManager.callNumber(
                    d.context,
                    number
                )

            if (success) {

                status("Calling $contactName")

                speak("Calling $contactName")

            } else {

                status("Call permission denied")

                speak(
                    "Please allow phone permissions"
                )
            }

        } else {

            status("Contact not found")

            speak(
                "I couldn't find that contact"
            )
        }

        return
    }

    // ---------------- OPEN LAST APP ----------------
    if (input.contains("open it again")) {

        val last = d.getLastOpenedApp()

        if (last.isNotEmpty()) {
            val apps = d.getApps()
            val match = apps[last]

            if (match != null) {
                val success = d.openApp(match)

                if (success) {
                    status("Opening $last")
                    speak("Opening $last")
                }
            } else {
                status("Not found")
                speak("App not found")
            }
        } else {
            status("No history")
            speak("Nothing opened before")
        }
        return
    }

    // ---------------- OPEN APP ----------------
    if (input.startsWith("open ")) {

        val query = input.removePrefix("open ").trim()
        val apps = d.getApps()

        val best = apps.entries
            .map { it to AppLauncher.scoreMatch(query, it.key) }
            .maxByOrNull { it.second }

        if (best != null && best.second > 0) {

            val success = d.openApp(best.first.value)

            if (success) {
                d.setLastOpenedApp(best.first.key)
                status("Opening ${best.first.key}")
                speak("Opening ${best.first.key}")
            } else {
                status("App error")
                speak("Couldn't open app")
            }

        } else {
            status("No match found")
            speak("I couldn't find that app")
        }

        return
    }
    //---------------- FLASHLIGHT TURN ON ----------------

    if (
        input.contains("turn on flashlight") ||
        input.contains("flashlight on") ||
        input.contains("torch on")
    ) {

        FlashlightManager.turnOn(
            d.context
        )

        status("Flashlight On")

        speak(
            "Turning on flashlight"
        )

        return
    }

    //---------------- FLASHLIGHT TURN OFF ----------------

    if (
        input.contains("turn off flashlight") ||
        input.contains("flashlight off") ||
        input.contains("torch off") ||
        input.contains("turn it off")
    ) {

        FlashlightManager.turnOff(
            d.context
        )

        status("Flashlight Off")

        speak(
            "Turning off flashlight"
        )

        return
    }

    status("Unknown command")
    speak("I didn't understand that")
}