package com.trainingtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.trainingtracker.data.seedDefaultDataIfNeeded
import com.trainingtracker.ui.nav.TrainingTrackerNav
import com.trainingtracker.ui.theme.TrainingTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TrainingTrackerApp
        lifecycleScope.launch {
            seedDefaultDataIfNeeded(app.database)
        }
        setContent {
            TrainingTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TrainingTrackerNav(
                        database = app.database,
                        onLanguageChange = { lang ->
                            getSharedPreferences("app", MODE_PRIVATE).edit()
                                .putString("app_lang", lang).apply()
                            val tag = if (lang == "zh") "zh-CN" else lang
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                            recreate()
                        }
                    )
                }
            }
        }
    }
}
