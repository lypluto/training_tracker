package com.trainingtracker.ui

import com.trainingtracker.R

object IconRes {
    fun categoryIcon(name: String): Int = when (name) {
        "Chest" -> R.drawable.ic_category_chest
        "Back" -> R.drawable.ic_category_back
        "Shoulders" -> R.drawable.ic_category_shoulders
        "Arms" -> R.drawable.ic_category_arms
        "Lower Body" -> R.drawable.ic_category_lowerbody
        "Abs" -> R.drawable.ic_category_abs
        "Cardio" -> R.drawable.ic_category_cardio
        else -> R.drawable.ic_category_others
    }

    fun exerciseIcon(name: String, measurementType: String): Int = when (name) {
        "Bench Press", "Incline Press", "Cable Crossover" -> R.drawable.ic_exercise_bench
        "Lat Pulldown", "Seated Row", "Single-Arm Dumbbell Row" -> R.drawable.ic_exercise_row
        "Pull-up" -> R.drawable.ic_exercise_pullup
        "Seated Dumbbell Press", "Lateral Raise", "Cable Lateral Raise", "Face Pull" -> R.drawable.ic_exercise_weight
        "Biceps Curl" -> R.drawable.ic_exercise_curl
        "Squat" -> R.drawable.ic_exercise_squat
        "Deadlift" -> R.drawable.ic_exercise_deadlift
        "Ab Wheel", "Hanging Leg Raise" -> R.drawable.ic_exercise_abs
        "Treadmill Incline Walking" -> R.drawable.ic_exercise_treadmill
        "Walking", "Jogging" -> R.drawable.ic_exercise_run
        else -> when (measurementType) {
            "time" -> R.drawable.ic_exercise_time
            "count" -> R.drawable.ic_exercise_count
            else -> R.drawable.ic_exercise_weight
        }
    }
}
