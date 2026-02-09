package com.dawid.frontend.macro.history.controller

import com.dawid.frontend.macro.FullDayLog
import com.dawid.frontend.macro.UserMacroGoals
import org.threeten.bp.LocalDate

/**
 * UI state for the Macro History screen.
 */
data class MacroHistoryState(
    val start: LocalDate = LocalDate.now().minusDays(7),
    val end: LocalDate = LocalDate.now(),
    val showCalendarDialog: Boolean = false,
    val selectedTab: String = "list",

    val isLoading: Boolean = false,
    val error: String? = null,
    val fullDayLogs: List<FullDayLog> = emptyList(),
    val goals: UserMacroGoals? = null
) {
    val avgCalories: Int
        get() = if (fullDayLogs.isNotEmpty())
            (fullDayLogs.sumOf { it.totalCalories } / fullDayLogs.size).toInt()
        else 0

    val avgProtein: Int
        get() = if (fullDayLogs.isNotEmpty())
            (fullDayLogs.sumOf { it.totalProtein } / fullDayLogs.size).toInt()
        else 0

    val avgFats: Int
        get() = if (fullDayLogs.isNotEmpty())
            (fullDayLogs.sumOf { it.totalFats } / fullDayLogs.size).toInt()
        else 0

    val avgCarbs: Int
        get() = if (fullDayLogs.isNotEmpty())
            (fullDayLogs.sumOf { it.totalCarbohydrates } / fullDayLogs.size).toInt()
        else 0

    val goalAchievementPercent: Int
        get() {
            val goal = goals ?: return 0
            if (goal.calorieGoal == 0 || fullDayLogs.isEmpty()) return 0
            val avgPct = fullDayLogs.map { log ->
                val pct = (log.totalCalories / goal.calorieGoal * 100).toInt()
                pct.coerceAtMost(100)
            }.average().toInt()
            return avgPct
        }

    val proteinData: List<Float>
        get() = fullDayLogs.map { it.totalProtein.toFloat() }

    val fatData: List<Float>
        get() = fullDayLogs.map { it.totalFats.toFloat() }

    val carbsData: List<Float>
        get() = fullDayLogs.map { it.totalCarbohydrates.toFloat() }
}
