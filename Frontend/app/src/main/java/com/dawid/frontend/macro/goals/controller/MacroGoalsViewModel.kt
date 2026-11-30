package com.dawid.frontend.macro.goals.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.MacroGoalsCache
import com.dawid.frontend.macro.UserMacroGoalsRequest
import com.dawid.frontend.macro.service.MacroService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MacroGoalsState(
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
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class MacroGoalsViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(MacroGoalsState())
    val state: StateFlow<MacroGoalsState> = _state.asStateFlow()

    private val macroService = ApiProvider.create<MacroService>()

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

    fun loadGoals() {
        viewModelScope.launch {
            MacroGoalsCache.loadIfNeeded(getString)
        }
    }

    fun updateCalorieGoal(value: Int) { _state.update { it.copy(calorieGoal = value, isSaved = false) } }
    fun updateProteinGoal(value: Int) { _state.update { it.copy(proteinGoal = value, isSaved = false) } }
    fun updateFatGoal(value: Int) { _state.update { it.copy(fatGoal = value, isSaved = false) } }
    fun updateCarbGoal(value: Int) { _state.update { it.copy(carbGoal = value, isSaved = false) } }
    fun updateSugarGoal(value: Int) { _state.update { it.copy(sugarGoal = value, isSaved = false) } }
    fun updateSaturatedFatGoal(value: Int) { _state.update { it.copy(saturatedFatGoal = value, isSaved = false) } }
    fun updateFiberGoal(value: Int) { _state.update { it.copy(fiberGoal = value, isSaved = false) } }
    fun updateSaltGoal(value: Int) { _state.update { it.copy(saltGoal = value, isSaved = false) } }
    fun updateSodiumGoal(value: Int) { _state.update { it.copy(sodiumGoal = value, isSaved = false) } }
    fun updateCaffeineGoal(value: Int) { _state.update { it.copy(caffeineGoal = value, isSaved = false) } }
    fun updateCholesterolGoal(value: Int) { _state.update { it.copy(cholesterolGoal = value, isSaved = false) } }

    fun saveGoals() {
        val s = _state.value
        val request = UserMacroGoalsRequest(
            calorieGoal = s.calorieGoal,
            carbohydrateGoal = s.carbGoal,
            proteinGoal = s.proteinGoal,
            fatGoal = s.fatGoal,
            sugarGoal = s.sugarGoal,
            saturatedFatGoal = s.saturatedFatGoal,
            fiberGoal = s.fiberGoal,
            saltGoal = s.saltGoal,
            sodiumGoal = s.sodiumGoal,
            caffeineGoal = s.caffeineGoal,
            cholesterolGoal = s.cholesterolGoal
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, isSaved = false, error = null) }

            val call: suspend () -> retrofit2.Response<com.dawid.frontend.macro.UserMacroGoals> =
                if (s.goalsId != null) {
                    { macroService.patchGoals(s.goalsId, request) }
                } else {
                    { macroService.createGoals(request) }
                }

            handleApiResponse(
                call = call,
                onSuccess = { goals ->
                    MacroGoalsCache.updateCachedGoals(goals)
                    _state.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true,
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
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isSaving = false, error = error) }
                }
            )
        }
    }
}
