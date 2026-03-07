package com.trainingtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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
            val savedLang = getSharedPreferences("app", MODE_PRIVATE).getString("app_lang", "bi") ?: "bi"
            TrainingTrackerTheme {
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
