package com.dawid.frontend.macro.daily.controller


data class DailyMacroState(
    val proteinGoal: Int = 1,
    val fatGoal: Int = 1,
    val carbGoal: Int = 2,
    val calorieGoal: Int = 3,
    val proteinConsumed: Int = 4,
    val fatConsumed: Int = 5,
    val carbConsumed: Int = 5,
    val totalCalories: Int = 5,
    val caloriesProgress: Float = 5f
)