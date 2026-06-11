package com.example.fitsync.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage {
    GEORGIAN, ENGLISH
}

object LanguageConfig {
    var currentLanguage by mutableStateOf(AppLanguage.GEORGIAN)

    private const val PREFS_NAME = "user_prefs"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_LANGUAGE_SET = "language_set"

    fun loadLanguage(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANGUAGE, null)
        if (saved != null) {
            currentLanguage = AppLanguage.valueOf(saved)
        }
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        currentLanguage = language
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LANGUAGE, language.name)
            .putBoolean(KEY_LANGUAGE_SET, true)
            .apply()
    }

    fun isLanguageSet(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LANGUAGE_SET, false)
    }
}