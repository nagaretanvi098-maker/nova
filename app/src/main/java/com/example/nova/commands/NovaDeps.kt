package com.example.nova.commands

import android.content.Context
import android.content.SharedPreferences

data class NovaDeps(

    val context: Context,

    // UI
    val setStatus: (String) -> Unit,

    // Speech
    val speak: (String) -> Unit,

    // Memory
    val notes: MutableList<String>,
    val reminders: MutableList<String>,

    // Storage
    val prefs: SharedPreferences,

    // Apps
    val getApps: () -> Map<String, String>,
    val openApp: (String) -> Boolean,

    // Search
    val searchWeb: (String) -> Unit,

    // Recently opened app
    val getLastOpenedApp: () -> String,
    val setLastOpenedApp: (String) -> Unit

)