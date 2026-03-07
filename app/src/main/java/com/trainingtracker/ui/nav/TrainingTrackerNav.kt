package com.trainingtracker.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.trainingtracker.data.AppDatabase
import com.trainingtracker.ui.screens.bodypart.BodyPartDetailScreen
import com.trainingtracker.ui.screens.exercise.ExerciseDetailScreen
import com.trainingtracker.ui.screens.home.HomeScreen

@Composable
fun TrainingTrackerNav(
    database: AppDatabase,
    currentLanguage: String,
    themePref: String,
    onThemeChange: (String) -> Unit,
    stylePref: String,
    onStyleChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit = {}
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                database = database,
                currentLanguage = currentLanguage,
                themePref = themePref,
                onThemeChange = onThemeChange,
                stylePref = stylePref,
                onStyleChange = onStyleChange,
                onBodyPartClick = { id -> navController.navigate("bodypart/$id") },
                onAddCustom = { navController.navigate("home") },
                onLanguageChange = onLanguageChange
            )
        }
        composable(
            route = "bodypart/{bodyPartId}",
            arguments = listOf(navArgument("bodyPartId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bodyPartId = backStackEntry.arguments?.getLong("bodyPartId") ?: 0L
            BodyPartDetailScreen(
                database = database,
                bodyPartId = bodyPartId,
                currentLanguage = currentLanguage,
                onBack = { navController.popBackStack() },
                onExerciseClick = { exerciseId -> navController.navigate("exercise/$exerciseId") }
            )
        }
        composable(
            route = "exercise/{exerciseId}",
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getLong("exerciseId") ?: 0L
            ExerciseDetailScreen(
                database = database,
                exerciseId = exerciseId,
                currentLanguage = currentLanguage,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
