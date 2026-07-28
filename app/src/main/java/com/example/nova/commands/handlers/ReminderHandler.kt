package com.example.nova.commands.handlers

import androidx.core.content.edit
import com.example.nova.commands.NovaDeps
import com.example.nova.managers.ReminderManager

object ReminderHandler {

    fun handle(input: String, d: NovaDeps): Boolean {

        fun status(msg: String) = d.setStatus(msg)
        fun speak(msg: String) = d.speak(msg)

        if (
            input.startsWith("remind me to") &&
            input.contains(" at ")
        ) {

            val task = input
                .substringAfter("remind me to")
                .substringBefore(" at ")
                .trim()

            val timeText =
                input.substringAfter(" at ").trim()

            val regex =
                Regex("(\\d{1,2})(:(\\d{2}))?\\s*(am|pm|a.m.|p.m.)")

            val match = regex.find(timeText)

            if (match != null) {

                var hour =
                    match.groupValues[1].toInt()

                val minute =
                    match.groupValues[3]
                        .ifEmpty { "0" }
                        .toInt()

                val amPm =
                    match.groupValues[4]

                if ((amPm == "pm" || amPm == "p.m.") && hour != 12)
                    hour += 12

                if ((amPm == "am" || amPm == "a.m.") && hour == 12)
                    hour = 0

                ReminderManager.scheduleReminderAtTime(
                    d.context,
                    task,
                    hour,
                    minute
                )

                d.reminders.add("$task — $timeText")

                d.prefs.edit {
                    putStringSet(
                        "reminders",
                        d.reminders.toSet()
                    )
                }

                status("Reminder set")
                speak("Reminder set for $timeText")

            } else {

                status("Invalid time")
                speak("I couldn't understand the time")

            }

            return true
        }

        if (input.startsWith("remind me to")) {

            val reminder =
                input.removePrefix("remind me to").trim()

            d.reminders.add(reminder)

            d.prefs.edit {
                putStringSet(
                    "reminders",
                    d.reminders.toSet()
                )
            }

            status("Reminder saved")
            speak("Saved reminder")

            return true
        }

        if (input.contains("show reminders")) {

            if (d.reminders.isEmpty()) {

                status("No reminders")
                speak("No reminders")

            } else {

                status(d.reminders.joinToString("\n"))
                speak("You have ${d.reminders.size} reminders")

            }

            return true
        }

        return false
    }
}