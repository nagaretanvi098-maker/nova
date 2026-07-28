package com.example.nova.managers

import android.content.Context
import android.content.Intent

object AppLauncher {

    fun getInstalledApps(context: Context): Map<String, String> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = context.packageManager.queryIntentActivities(intent, 0)

        return apps.associate {
            val name = it.loadLabel(context.packageManager).toString().lowercase()
            val packageName = it.activityInfo.packageName
            name to packageName
        }
    }

    fun openApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (intent != null) {
            context.startActivity(intent)
            true
        } else false
    }

    fun scoreMatch(input: String, appName: String): Int {
        val text = input.lowercase()
        val name = appName.lowercase()

        var score = 0

        if (text == name) score += 120
        if (name.contains(text)) score += 80
        if (text.contains(name)) score += 70

        text.split(" ").forEach { t ->
            if (name.contains(t)) score += 20
        }

        return score
    }
}