package com.example.nova

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

// =====================================================
// WEB SEARCH
// =====================================================


object SearchManager {

    fun searchWeb(
        context: Context,
        query: String
    ) {

        val url =
            "https://www.google.com/search?q=" +
                    java.net.URLEncoder.encode(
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