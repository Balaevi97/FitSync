package com.example.fitsync.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage {
    GEORGIAN, ENGLISH
}

object LanguageConfig {
    var currentLanguage by mutableStateOf(AppLanguage.GEORGIAN)
}