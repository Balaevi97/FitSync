package com.example.fitsync

import android.app.Application
import com.example.fitsync.util.LanguageConfig
import com.example.fitsync.util.WaterReminderScheduler

class WorkoutApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LanguageConfig.loadLanguage(this)
        WaterReminderScheduler.schedule(this)
    }
}