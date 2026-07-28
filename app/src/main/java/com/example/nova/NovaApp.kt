package com.example.nova

import android.app.Application
import com.example.nova.speech.NovaTTS

class NovaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NovaTTS.init(this)
    }
}