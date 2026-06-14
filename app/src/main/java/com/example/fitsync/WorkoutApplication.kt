package com.example.fitsync

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.fitsync.util.LanguageConfig
import com.example.fitsync.util.WaterReminderScheduler

class WorkoutApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        LanguageConfig.loadLanguage(this)
        WaterReminderScheduler.schedule(this)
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