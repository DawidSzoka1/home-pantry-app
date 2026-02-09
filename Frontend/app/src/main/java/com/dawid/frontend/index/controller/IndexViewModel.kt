package com.dawid.frontend.index.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.MacroGoalsCache
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import com.dawid.frontend.macro.service.MacroService
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class IndexViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(IndexState())
    val state: StateFlow<IndexState> = _state.asStateFlow()

    private val recipeService = ApiProvider.create<RecipeService>()
    private val macroService = ApiProvider.create<MacroService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()
    private var isLoaded = false

    fun loadData() {
        if (isLoaded) return
        isLoaded = true
        loadRecommendations()
        loadTodayMacro()
        loadExpiringItems()
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingRecommendations = true, error = null) }
            handleApiResponse(
                call = { recipeService.getRecommendations(limit = 10) },
                onSuccess = { wrapper ->
                    _state.update {
                        it.copy(
                            isLoadingRecommendations = false,
                            recommendations = wrapper.data
                        )
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoadingRecommendations = false, error = error) }
                },
                onNotFound = {
                    _state.update {
                        it.copy(isLoadingRecommendations = false, recommendations = emptyList())
                    }
                }
            )
        }
    }

    private fun loadTodayMacro() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMacro = true) }

            // Load goals from cache
            MacroGoalsCache.loadIfNeeded(getString)
            val goals = MacroGoalsCache.goals.value
            val hasGoals = goals != null && (goals.calorieGoal > 0 || goals.proteinGoal > 0
                    || goals.fatGoal > 0 || goals.carbohydrateGoal > 0)

            // Load today's consumed data
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            handleApiResponse(
                call = { macroService.getFullDayLogByDate(today) },
                onSuccess = { wrapper ->
                    val log = wrapper.data
                    _state.update {
                        it.copy(
                            isLoadingMacro = false,
                            hasGoals = hasGoals,
                            calorieGoal = goals?.calorieGoal ?: 0,
                            proteinGoal = goals?.proteinGoal ?: 0,
                            fatGoal = goals?.fatGoal ?: 0,
                            carbGoal = goals?.carbohydrateGoal ?: 0,
                            caloriesConsumed = log.totalCalories.toInt(),
                            proteinConsumed = log.totalProtein.toInt(),
                            fatConsumed = log.totalFats.toInt(),
                            carbConsumed = log.totalCarbohydrates.toInt()
                        )
                    }
                },
                getString = getString,
                onError = {
                    // Still show goals even if today's log fails
                    _state.update {
                        it.copy(
                            isLoadingMacro = false,
                            hasGoals = hasGoals,
                            calorieGoal = goals?.calorieGoal ?: 0,
                            proteinGoal = goals?.proteinGoal ?: 0,
                            fatGoal = goals?.fatGoal ?: 0,
                            carbGoal = goals?.carbohydrateGoal ?: 0
                        )
                    }
                },
                onNotFound = {
                    // No log for today yet — show goals with 0 consumed
                    _state.update {
                        it.copy(
                            isLoadingMacro = false,
                            hasGoals = hasGoals,
                            calorieGoal = goals?.calorieGoal ?: 0,
                            proteinGoal = goals?.proteinGoal ?: 0,
                            fatGoal = goals?.fatGoal ?: 0,
                            carbGoal = goals?.carbohydrateGoal ?: 0
                        )
                    }
                }
            )
        }
    }

    private fun loadExpiringItems() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingExpiring = true) }
            handleApiResponse(
                call = {
                    inventoryItemService.getAllPaginated(
                        page = 1,
                        pageSize = 10,
                        ordering = "expiration_date",
                        filters = emptyMap()
                    )
                },
                onSuccess = { paginated ->
                    val today = LocalDate.now()
                    val sevenDaysFromNow = today.plusDays(7)
                    val expiring = paginated.results.filter { item ->
                        item.expirationDate != null && try {
                            val expiryDate = LocalDate.parse(item.expirationDate)
                            !expiryDate.isAfter(sevenDaysFromNow)
                        } catch (_: Exception) {
                            false
                        }
                    }
                    _state.update {
                        it.copy(
                            isLoadingExpiring = false,
                            expiringItems = expiring,
                            expiringCount = expiring.size
                        )
                    }
                },
                getString = getString,
                onError = {
                    _state.update { it.copy(isLoadingExpiring = false) }
                }
            )
        }
    }

    fun refreshRecommendations() {
        isLoaded = false
        loadRecommendations()
    }
}
