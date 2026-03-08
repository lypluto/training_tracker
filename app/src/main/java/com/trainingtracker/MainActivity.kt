package com.trainingtracker

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.trainingtracker.data.importFromCsv
import com.trainingtracker.data.seedDefaultDataIfNeeded
import com.trainingtracker.ui.nav.TrainingTrackerNav
import com.trainingtracker.ui.screens.splash.SplashScreen
import com.trainingtracker.ui.theme.TrainingTrackerTheme
import java.io.File
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("app", Context.MODE_PRIVATE)
        val savedLang = prefs.getString("app_lang", "bi") ?: "bi"
        val tag = when (savedLang) {
            "zh" -> "zh-CN"
            "en" -> "en"
            else -> "en" // "bi" -> use English for main UI
        }
        val locale = java.util.Locale.forLanguageTag(tag)
        val config = newBase.resources.configuration
        config.setLocale(locale)
        config.setLocales(android.os.LocaleList(locale))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TrainingTrackerApp
        lifecycleScope.launch {
            seedDefaultDataIfNeeded(app.database)
            // One-time import: if this file exists, import CSV then delete it (no UI).
            val importFile = getExternalFilesDir(null)?.let { File(it, "training_tracker_import.csv") }
            if (importFile != null && importFile.exists()) {
                try {
                    val csv = importFile.readText()
                    importFromCsv(app.database, csv)
                    importFile.delete()
                } catch (_: Exception) { }
            }
        }
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            val prefs = getSharedPreferences("app", MODE_PRIVATE)
            val savedLang = prefs.getString("app_lang", "bi") ?: "bi"
            var themePref by remember {
                mutableStateOf(prefs.getString("app_theme", "system") ?: "system")
            }
            var stylePref by remember {
                mutableStateOf(prefs.getString("app_style", "blue") ?: "blue")
            }
            val isDarkTheme = when (themePref) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            TrainingTrackerTheme(darkTheme = isDarkTheme, stylePref = stylePref) {
                if (showSplash) {
                    SplashScreen(onFinish = { showSplash = false })
                } else {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        TrainingTrackerNav(
                            database = app.database,
                            currentLanguage = savedLang,
                            themePref = themePref,
                            onThemeChange = {
                                themePref = it
                                prefs.edit().putString("app_theme", it).apply()
                            },
                            stylePref = stylePref,
                            onStyleChange = {
                                stylePref = it
                                prefs.edit().putString("app_style", it).apply()
                            },
                            onLanguageChange = { lang ->
                                prefs.edit().putString("app_lang", lang).apply()
                                // Apply locale so stringResource() uses the right language after recreate
                                val tag = when (lang) {
                                    "zh" -> "zh-CN"
                                    "en" -> "en"
                                    else -> "en" // "bi" -> use English for main UI
                                }
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                                recreate()
                            }
                        )
                    }
                }
            }
        }
    }
}
