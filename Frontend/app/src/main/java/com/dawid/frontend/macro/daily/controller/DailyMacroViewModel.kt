package com.dawid.frontend.macro.daily.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.MacroGoalsCache
import com.dawid.frontend.macro.DailyLogRequest
import com.dawid.frontend.macro.UserMacroGoalsRequest
import com.dawid.frontend.macro.service.MacroService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

class DailyMacroViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(DailyMacroState())
    val dailyMacroState: StateFlow<DailyMacroState> = _state.asStateFlow()

    private val macroService = ApiProvider.create<MacroService>()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private var isDataLoaded = false

    init {
        // Reactively collect goals from cache.
        // When goals are saved, both DailyMacro and MacroHistory update automatically.
        viewModelScope.launch {
            MacroGoalsCache.goals.collect { goals ->
                if (goals != null) {
                    _state.update {
                        it.copy(
                            goalsId = goals.id,
                            calorieGoal = goals.calorieGoal,
                            proteinGoal = goals.proteinGoal,
                            fatGoal = goals.fatGoal,
                            carbGoal = goals.carbohydrateGoal
                        )
                    }
                }
            }
        }
    }

    fun loadData() {
        if (isDataLoaded) return
        isDataLoaded = true
        loadGoals()
        loadDayData(_state.value.currentDate)
    }

    fun goToPreviousDay() {
        val newDate = _state.value.currentDate.minusDays(1)
        _state.update { it.copy(currentDate = newDate) }
        loadDayData(newDate)
    }

    fun goToNextDay() {
        val newDate = _state.value.currentDate.plusDays(1)
        if (newDate.isAfter(LocalDate.now())) return
        _state.update { it.copy(currentDate = newDate) }
        loadDayData(newDate)
    }

    private fun loadGoals() {
        viewModelScope.launch {
            MacroGoalsCache.loadIfNeeded(getString)
        }
    }

    /**
     * Load FullDayLog for a specific date using day-log/{date}/ endpoint.
     * Returns FullDayLog with nested daily_logs (no separate call needed).
     */
    private fun loadDayData(date: LocalDate) {
        val dateStr = date.format(dateFormatter)
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handleApiResponse(
                call = { macroService.getFullDayLogByDate(dateStr) },
                onSuccess = { wrapper ->
                    val dayLog = wrapper.data
                    _state.update {
                        it.copy(
                            isLoading = false,
                            fullDayLogId = dayLog.id,
                            totalCalories = dayLog.totalCalories.toInt(),
                            proteinConsumed = dayLog.totalProtein.toInt(),
                            fatConsumed = dayLog.totalFats.toInt(),
                            carbConsumed = dayLog.totalCarbohydrates.toInt(),
                            dailyLogs = dayLog.dailyLogs
                        )
                    }
                },
                getString = getString,
                onError = { /* non-404 error */ },
                onNotFound = {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            fullDayLogId = null,
                            totalCalories = 0,
                            proteinConsumed = 0,
                            fatConsumed = 0,
                            carbConsumed = 0,
                            dailyLogs = emptyList()
                        )
                    }
                }
            )
        }
    }

    fun saveGoals() {
        val state = _state.value
        val request = UserMacroGoalsRequest(
            calorieGoal = state.calorieGoal,
            carbohydrateGoal = state.carbGoal,
            proteinGoal = state.proteinGoal,
            fatGoal = state.fatGoal
        )

        viewModelScope.launch {
            _state.update { it.copy(isSavingGoals = true, goalsSaved = false) }

            if (state.goalsId != null) {
                handleApiResponse(
                    call = { macroService.patchGoals(state.goalsId, request) },
                    onSuccess = { goals ->
                        MacroGoalsCache.updateCachedGoals(goals)
                        _state.update {
                            it.copy(
                                isSavingGoals = false,
                                goalsSaved = true,
                                goalsId = goals.id,
                                calorieGoal = goals.calorieGoal,
                                proteinGoal = goals.proteinGoal,
                                fatGoal = goals.fatGoal,
                                carbGoal = goals.carbohydrateGoal
                            )
                        }
                    },
                    getString = getString,
                    onError = { error ->
                        _state.update { it.copy(isSavingGoals = false, error = error) }
                    }
                )
            } else {
                handleApiResponse(
                    call = { macroService.createGoals(request) },
                    onSuccess = { goals ->
                        MacroGoalsCache.updateCachedGoals(goals)
                        _state.update {
                            it.copy(
                                isSavingGoals = false,
                                goalsSaved = true,
                                goalsId = goals.id,
                                calorieGoal = goals.calorieGoal,
                                proteinGoal = goals.proteinGoal,
                                fatGoal = goals.fatGoal,
                                carbGoal = goals.carbohydrateGoal
                            )
                        }
                    },
                    getString = getString,
                    onError = { error ->
                        _state.update { it.copy(isSavingGoals = false, error = error) }
                    }
                )
            }
        }
    }

    fun addMeal() {
        val state = _state.value
        val productId = state.addMealProductId ?: return
        val amount = state.addMealAmount.toDoubleOrNull() ?: return

        viewModelScope.launch {
            _state.update { it.copy(isAddingMeal = true) }
            handleApiResponse(
                call = {
                    macroService.createDailyLog(
                        DailyLogRequest(
                            product = productId,
                            amountConsumed = amount,
                            mealType = state.addMealType
                        )
                    )
                },
                onSuccess = {
                    _state.update {
                        it.copy(
                            isAddingMeal = false,
                            showAddMealDialog = false,
                            addMealProductId = null,
                            addMealAmount = "",
                            addMealType = "snack"
                        )
                    }
                    loadDayData(state.currentDate)
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isAddingMeal = false, error = error) }
                }
            )
        }
    }

    fun deleteDailyLog(logId: Int) {
        viewModelScope.launch {
            handleApiResponse(
                call = { macroService.deleteDailyLog(logId) },
                onSuccess = {
                    loadDayData(_state.value.currentDate)
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(error = error) }
                }
            )
        }
    }

    // --- UI State Updates ---

    fun updateCalorieGoal(value: Int) {
        _state.update { it.copy(calorieGoal = value, goalsSaved = false) }
    }

    fun updateProteinGoal(value: Int) {
        _state.update { it.copy(proteinGoal = value, goalsSaved = false) }
    }

    fun updateFatGoal(value: Int) {
        _state.update { it.copy(fatGoal = value, goalsSaved = false) }
    }

    fun updateCarbGoal(value: Int) {
        _state.update { it.copy(carbGoal = value, goalsSaved = false) }
    }

    fun showAddMealDialog() {
        _state.update { it.copy(showAddMealDialog = true) }
    }

    fun hideAddMealDialog() {
        _state.update {
            it.copy(
                showAddMealDialog = false,
                addMealProductId = null,
                addMealAmount = "",
                addMealType = "snack"
            )
        }
    }

    fun updateAddMealProductId(productId: Int) {
        _state.update { it.copy(addMealProductId = productId) }
    }

    fun updateAddMealAmount(amount: String) {
        _state.update { it.copy(addMealAmount = amount) }
    }

    fun updateAddMealType(mealType: String) {
        _state.update { it.copy(addMealType = mealType) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun clearGoalsSaved() {
        _state.update { it.copy(goalsSaved = false) }
    }

    fun forceRefresh() {
        loadDayData(_state.value.currentDate)
    }
}
