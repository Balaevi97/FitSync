package com.example.fitsync

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.CatalogSeeder
import com.example.fitsync.util.LanguageConfig
import com.example.fitsync.util.WaterReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WorkoutApplication : Application(), ImageLoaderFactory {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        LanguageConfig.loadLanguage(this)
        WaterReminderScheduler.schedule(this)

        // წინასწარ ჩაშენებული ვარჯიშების სინქრონიზაცია (მხოლოდ ახალი პარტიები ემატება).
        appScope.launch {
            CatalogSeeder.sync(this@WorkoutApplication, AppDatabase.getDatabase(this@WorkoutApplication).workoutDao())
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}