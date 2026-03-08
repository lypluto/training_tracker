package com.trainingtracker

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.trainingtracker.data.AppDatabase

class TrainingTrackerApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }

    override fun onCreate() {
        super.onCreate()
        val savedLang = getSharedPreferences("app", MODE_PRIVATE).getString("app_lang", "bi") ?: "bi"
        val tag = when (savedLang) {
            "zh" -> "zh-CN"
            "en" -> "en"
            else -> "en" // "bi" or unknown: use English for main UI
        }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}
