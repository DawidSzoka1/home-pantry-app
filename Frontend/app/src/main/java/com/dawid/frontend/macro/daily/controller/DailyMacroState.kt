package com.dawid.frontend.macro.daily.controller

import com.dawid.frontend.macro.DailyLog
import com.dawid.frontend.macro.MealType
import org.threeten.bp.LocalDate

/**
 * UI state for the Daily Macro screen.
 */
data class DailyMacroState(
    val currentDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = false,
    val error: String? = null,

    // Goals
    val goalsId: Int? = null,
    val calorieGoal: Int = 2000,
    val proteinGoal: Int = 100,
    val fatGoal: Int = 0,
    val carbGoal: Int = 0,
    val isSavingGoals: Boolean = false,
    val goalsSaved: Boolean = false,

    // Consumed totals (from FullDayLog)
    val totalCalories: Int = 0,
    val proteinConsumed: Int = 0,
    val fatConsumed: Int = 0,
    val carbConsumed: Int = 0,

    // Daily logs (individual meals from FullDayLog.daily_logs)
    val dailyLogs: List<DailyLog> = emptyList(),
    val fullDayLogId: Int? = null,

    // Add meal dialog
    val showAddMealDialog: Boolean = false,
    val addMealProductId: Int? = null,
    val addMealAmount: String = "",
    val addMealType: String = "snack",
    val isAddingMeal: Boolean = false
) {
    val caloriesProgress: Float
        get() = if (calorieGoal > 0) (totalCalories.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f

    val isToday: Boolean
        get() = currentDate == LocalDate.now()

    val formattedDate: String
        get() = "${currentDate.dayOfMonth} ${currentDate.month.name.lowercase().replaceFirstChar { it.uppercase() }}"

    /** Daily logs grouped by meal type in order: breakfast, lunch, dinner, snack */
    val logsByMealType: Map<MealType, List<DailyLog>>
        get() {
            val grouped = dailyLogs.groupBy { log ->
                MealType.entries.find { it.value == log.mealType } ?: MealType.SNACK
            }
            return MealType.entries.associateWith { grouped[it] ?: emptyList() }
                .filter { it.value.isNotEmpty() }
        }
}
