package com.dawid.frontend.recipe.controller

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.UserProfileCache
import com.dawid.frontend.global.views.details.BaseDetailsViewModel
import com.dawid.frontend.macro.LogRecipeRequest
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.service.MacroService
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UseRecipeState(
    val servings: String = "1",
    val mealType: MealType = MealType.LUNCH,
    val deductFromInventory: Boolean = true,
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val error: String? = null,
    val previewCalories: Double = 0.0,
    val previewProtein: Double = 0.0,
    val previewFat: Double = 0.0,
    val previewCarbs: Double = 0.0
)

class RecipeDetailsViewModel(application: Application) :
    BaseDetailsViewModel<Recipe>(application) {

    private val api = ApiProvider.create<RecipeService>()
    private val macroService = ApiProvider.create<MacroService>()

    private val _isOwnRecipe = MutableStateFlow(false)
    val isOwnRecipe: StateFlow<Boolean> = _isOwnRecipe.asStateFlow()

    private val _similarRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val similarRecipes: StateFlow<List<Recipe>> = _similarRecipes.asStateFlow()

    private val _isLoadingSimilar = MutableStateFlow(false)
    val isLoadingSimilar: StateFlow<Boolean> = _isLoadingSimilar.asStateFlow()

    private val _showUseRecipeSheet = MutableStateFlow(false)
    val showUseRecipeSheet: StateFlow<Boolean> = _showUseRecipeSheet.asStateFlow()

    private val _useRecipeState = MutableStateFlow(UseRecipeState())
    val useRecipeState: StateFlow<UseRecipeState> = _useRecipeState.asStateFlow()

    override suspend fun fetchItem(id: String) = api.getRecipe(id.toInt())

    fun loadRecipe(id: String) {
        loadItem(id)
    }

    fun checkOwnership() {
        val recipe = _uiState.value.item ?: return
        val currentUserId = UserProfileCache.profile.value?.id
        _isOwnRecipe.value = currentUserId != null && recipe.createdBy == currentUserId
    }

    fun loadSimilarRecipes(recipeId: Int) {
        viewModelScope.launch {
            _isLoadingSimilar.value = true
            handleApiResponse(
                call = { api.getSimilarRecipes(recipeId, limit = 5) },
                onSuccess = { wrapper ->
                    _similarRecipes.value = wrapper.data
                    _isLoadingSimilar.value = false
                },
                getString = getString,
                onError = {
                    _isLoadingSimilar.value = false
                },
                onNotFound = {
                    _similarRecipes.value = emptyList()
                    _isLoadingSimilar.value = false
                }
            )
        }
    }

    // --- Use Recipe Sheet ---

    fun showUseRecipe() {
        val recipe = _uiState.value.item ?: return
        val servings = (recipe.servings ?: 1).coerceAtLeast(1)
        _useRecipeState.value = UseRecipeState(
            servings = "1",
            previewCalories = (recipe.totalCalories ?: 0.0) / servings,
            previewProtein = (recipe.totalProtein ?: 0.0) / servings,
            previewFat = (recipe.totalFat ?: 0.0) / servings,
            previewCarbs = (recipe.totalCarbs ?: 0.0) / servings
        )
        _showUseRecipeSheet.value = true
    }

    fun dismissUseRecipe() {
        _showUseRecipeSheet.value = false
        _useRecipeState.value = UseRecipeState()
    }

    fun updateUseRecipeServings(s: String) {
        _useRecipeState.update { it.copy(servings = s) }
        recalculateUseRecipePreview()
    }

    fun updateUseRecipeMealType(mt: MealType) {
        _useRecipeState.update { it.copy(mealType = mt) }
    }

    fun toggleUseRecipeDeduction() {
        _useRecipeState.update { it.copy(deductFromInventory = !it.deductFromInventory) }
    }

    private fun recalculateUseRecipePreview() {
        val recipe = _uiState.value.item ?: return
        val servingsVal = _useRecipeState.value.servings.toDoubleOrNull() ?: return
        val recipeServings = (recipe.servings ?: 1).coerceAtLeast(1)
        val factor = servingsVal / recipeServings

        _useRecipeState.update {
            it.copy(
                previewCalories = (recipe.totalCalories ?: 0.0) * factor,
                previewProtein = (recipe.totalProtein ?: 0.0) * factor,
                previewFat = (recipe.totalFat ?: 0.0) * factor,
                previewCarbs = (recipe.totalCarbs ?: 0.0) * factor
            )
        }
    }

    fun submitUseRecipe() {
        val recipe = _uiState.value.item ?: return
        val state = _useRecipeState.value
        val servingsVal = state.servings.toDoubleOrNull() ?: return

        viewModelScope.launch {
            _useRecipeState.update { it.copy(isSubmitting = true, error = null) }
            handleApiResponse(
                call = {
                    macroService.logRecipe(
                        LogRecipeRequest(
                            recipeId = recipe.id!!,
                            servingsConsumed = servingsVal,
                            mealType = state.mealType.value,
                            deductFromInventory = state.deductFromInventory
                        )
                    )
                },
                onSuccess = {
                    _useRecipeState.update { it.copy(isSubmitting = false, submitSuccess = true) }
                },
                getString = getString,
                onError = { error ->
                    _useRecipeState.update { it.copy(isSubmitting = false, error = error) }
                }
            )
        }
    }
}
