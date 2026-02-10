package com.dawid.frontend.macro.history.controller

import com.dawid.frontend.macro.FullDayLog
import com.dawid.frontend.macro.UserMacroGoals
import org.threeten.bp.LocalDate

data class ConsumedProductSummary(
    val productId: Int,
    val productName: String,
    val imageUrl: String?,
    val count: Int,
    val totalCalories: Double,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double
)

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

    val consumedProducts: List<ConsumedProductSummary>
        get() {
            val allLogs = fullDayLogs.flatMap { it.dailyLogs }
            return allLogs.groupBy { it.product }
                .map { (productId, logs) ->
                    val details = logs.firstNotNullOfOrNull { it.productDetails }
                    ConsumedProductSummary(
                        productId = productId,
                        productName = details?.name ?: "—",
                        imageUrl = details?.imageUrl,
                        count = logs.size,
                        totalCalories = logs.sumOf { it.consumedCalories },
                        totalProtein = logs.sumOf { it.consumedProtein },
                        totalCarbs = logs.sumOf { it.consumedCarbohydrates },
                        totalFat = logs.sumOf { it.consumedFat }
                    )
                }
                .sortedByDescending { it.count }
        }
}
