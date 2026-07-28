package com.example.nova.storage

import android.content.SharedPreferences

class MemoryStore(private val prefs: SharedPreferences) {

    fun loadNotes(): MutableList<String> {
        return prefs.getStringSet("notes", emptySet())
            ?.toMutableList()
            ?: mutableListOf()
    }

    fun loadReminders(): MutableList<String> {
        return prefs.getStringSet("reminders", emptySet())
            ?.toMutableList()
            ?: mutableListOf()
    }

    fun saveNotes(notes: List<String>) {
        prefs.edit().putStringSet("notes", notes.toSet()).apply()
    }

    fun saveReminders(reminders: List<String>) {
        prefs.edit().putStringSet("reminders", reminders.toSet()).apply()
    }
    fun isVoiceReminderEnabled(): Boolean {
        return prefs.getBoolean(
            "voice_reminders",
            true
        )
    }

    fun setVoiceReminderEnabled(
        enabled: Boolean
    ) {
        prefs.edit()
            .putBoolean(
                "voice_reminders",
                enabled
            )
            .apply()
    }

    fun isOverlayEnabled(): Boolean {
        return prefs.getBoolean(
            "overlay_enabled",
            false
        )
    }

    fun setOverlayEnabled(
        enabled: Boolean
    ) {
        prefs.edit()
            .putBoolean(
                "overlay_enabled",
                enabled
            )
            .apply()
    }
}