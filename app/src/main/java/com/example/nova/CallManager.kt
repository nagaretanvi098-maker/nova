package com.example.nova

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.Manifest
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager

object CallManager {

    fun callNumber(
        context: Context,
        number: String
    ): Boolean {

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val intent = Intent(
            Intent.ACTION_CALL,
            Uri.parse("tel:$number")
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
        )

        context.startActivity(intent)

        return true
    }
}