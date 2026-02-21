package com.dawid.frontend.macro.daily.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.MacroGoalsCache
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
        viewModelScope.launch {
            MacroGoalsCache.goals.collect { goals ->
                if (goals != null) {
                    _state.update {
                        it.copy(
                            goalsId = goals.id,
                            calorieGoal = goals.calorieGoal,
                            proteinGoal = goals.proteinGoal,
                            fatGoal = goals.fatGoal,
                            carbGoal = goals.carbohydrateGoal,
                            sugarGoal = goals.sugarGoal,
                            saturatedFatGoal = goals.saturatedFatGoal,
                            fiberGoal = goals.fiberGoal,
                            saltGoal = goals.saltGoal,
                            sodiumGoal = goals.sodiumGoal,
                            caffeineGoal = goals.caffeineGoal,
                            cholesterolGoal = goals.cholesterolGoal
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

    fun goToDate(date: LocalDate) {
        if (date.isAfter(LocalDate.now())) return
        _state.update { it.copy(currentDate = date) }
        loadDayData(date)
    }

    private fun loadGoals() {
        viewModelScope.launch {
            MacroGoalsCache.loadIfNeeded(getString)
        }
    }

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
                            sugarConsumed = dayLog.totalSugar,
                            saturatedFatConsumed = dayLog.totalSaturatedFat,
                            fiberConsumed = dayLog.totalFiber,
                            saltConsumed = dayLog.totalSalt,
                            sodiumConsumed = dayLog.totalSodium,
                            caffeineConsumed = dayLog.totalCaffeine,
                            cholesterolConsumed = dayLog.totalCholesterol,
                            avgNutriscore = dayLog.avgNutriscore,
                            avgNovaGroup = dayLog.avgNovaGroup,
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
                            sugarConsumed = 0.0,
                            saturatedFatConsumed = 0.0,
                            fiberConsumed = 0.0,
                            saltConsumed = 0.0,
                            sodiumConsumed = 0.0,
                            caffeineConsumed = 0.0,
                            cholesterolConsumed = 0.0,
                            avgNutriscore = null,
                            avgNovaGroup = null,
                            dailyLogs = emptyList()
                        )
                    }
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

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun forceRefresh() {
        loadDayData(_state.value.currentDate)
    }
}
