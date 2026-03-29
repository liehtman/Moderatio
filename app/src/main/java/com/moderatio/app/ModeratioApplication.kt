package com.moderatio.app

import android.app.Application
import com.moderatio.app.di.AppModule

class ModeratioApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
    }
}
