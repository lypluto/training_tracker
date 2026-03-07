package com.trainingtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.trainingtracker.data.importFromCsv
import com.trainingtracker.data.seedDefaultDataIfNeeded
import com.trainingtracker.ui.nav.TrainingTrackerNav
import com.trainingtracker.ui.screens.splash.SplashScreen
import com.trainingtracker.ui.theme.TrainingTrackerTheme
import java.io.File
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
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
            val savedLang = getSharedPreferences("app", MODE_PRIVATE).getString("app_lang", "bi") ?: "bi"
            TrainingTrackerTheme {
                if (showSplash) {
                    SplashScreen(onFinish = { showSplash = false })
                } else {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        TrainingTrackerNav(
                            database = app.database,
                            currentLanguage = savedLang,
                            onLanguageChange = { lang ->
                                getSharedPreferences("app", MODE_PRIVATE).edit()
                                    .putString("app_lang", lang).apply()
                                recreate()
                            }
                        )
                    }
                }
            }
        }
    }
}
