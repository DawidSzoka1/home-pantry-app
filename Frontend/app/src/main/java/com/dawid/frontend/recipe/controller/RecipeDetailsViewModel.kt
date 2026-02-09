package com.dawid.frontend.recipe.controller

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.UserProfileCache
import com.dawid.frontend.global.views.details.BaseDetailsViewModel
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Recipe details screen.
 * Extends BaseDetailsViewModel for consistent details loading.
 * Adds ownership check and similar recipes.
 */
class RecipeDetailsViewModel(application: Application) :
    BaseDetailsViewModel<Recipe>(application) {

    private val api = ApiProvider.create<RecipeService>()

    private val _isOwnRecipe = MutableStateFlow(false)
    val isOwnRecipe: StateFlow<Boolean> = _isOwnRecipe.asStateFlow()

    private val _similarRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val similarRecipes: StateFlow<List<Recipe>> = _similarRecipes.asStateFlow()

    private val _isLoadingSimilar = MutableStateFlow(false)
    val isLoadingSimilar: StateFlow<Boolean> = _isLoadingSimilar.asStateFlow()

    override suspend fun fetchItem(id: String) = api.getRecipe(id.toInt())

    /**
     * Load recipe and check ownership.
     */
    fun loadRecipe(id: String) {
        loadItem(id)
    }

    /**
     * Check if the loaded recipe belongs to the current user.
     * Also triggers loading of similar recipes.
     */
    fun checkOwnership() {
        val recipe = _uiState.value.item ?: return
        val currentUserId = UserProfileCache.profile.value?.id
        _isOwnRecipe.value = currentUserId != null && recipe.createdBy == currentUserId
    }

    /**
     * Load similar recipes for the given recipe ID.
     */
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
}
