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
    val sugarGoal: Int = 0,
    val saturatedFatGoal: Int = 0,
    val fiberGoal: Int = 0,
    val saltGoal: Int = 0,
    val sodiumGoal: Int = 0,
    val caffeineGoal: Int = 0,
    val cholesterolGoal: Int = 0,

    // Consumed totals (from FullDayLog)
    val totalCalories: Int = 0,
    val proteinConsumed: Int = 0,
    val fatConsumed: Int = 0,
    val carbConsumed: Int = 0,
    val sugarConsumed: Double = 0.0,
    val saturatedFatConsumed: Double = 0.0,
    val fiberConsumed: Double = 0.0,
    val saltConsumed: Double = 0.0,
    val sodiumConsumed: Double = 0.0,
    val caffeineConsumed: Double = 0.0,
    val cholesterolConsumed: Double = 0.0,
    val avgNutriscore: String? = null,
    val avgNovaGroup: Double? = null,

    // Daily logs (individual meals from FullDayLog.daily_logs)
    val dailyLogs: List<DailyLog> = emptyList(),
    val fullDayLogId: Int? = null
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
