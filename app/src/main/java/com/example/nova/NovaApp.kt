package com.example.nova

import android.app.Application

class NovaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NovaTTS.init(this)
    }
}