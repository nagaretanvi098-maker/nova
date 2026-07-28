package com.example.nova.managers

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import java.net.URLEncoder

object SearchManager {

    fun searchWeb(
        context: Context,
        query: String
    ) {

        val url =
            "https://www.google.com/search?q=" +
                    URLEncoder.encode(
                        query,
                        "UTF-8"
                    )

        val intent = Intent(
            Intent.ACTION_VIEW,
            url.toUri()
        )

        context.startActivity(intent)
    }
}