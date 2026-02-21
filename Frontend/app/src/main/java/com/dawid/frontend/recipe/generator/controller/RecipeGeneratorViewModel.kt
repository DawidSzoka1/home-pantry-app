package com.dawid.frontend.recipe.generator.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.RecipeGenerateRequest
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipeGeneratorState(
    val inventories: List<Inventory> = emptyList(),
    val selectedInventoryIds: Set<Int> = emptySet(),
    val count: Int = 2,
    val onlyMakeable: Boolean = true,
    val recipes: List<Recipe> = emptyList(),
    val isLoadingInventories: Boolean = true,
    val isGenerating: Boolean = false,
    val hasGenerated: Boolean = false,
    val isFallback: Boolean = false,
    val inventoryProductCount: Int = 0,
    val totalCandidates: Int = 0,
    val error: String? = null
)

class RecipeGeneratorViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(RecipeGeneratorState())
    val state: StateFlow<RecipeGeneratorState> = _state.asStateFlow()

    private val inventoryService = ApiProvider.create<InventoryService>()
    private val recipeService = ApiProvider.create<RecipeService>()

    fun loadInventories() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingInventories = true, error = null) }
            handleApiResponse(
                call = { inventoryService.getAllPaginated(pageSize = 100, filters = emptyMap()) },
                onSuccess = { response ->
                    _state.update { it.copy(inventories = response.results, isLoadingInventories = false) }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoadingInventories = false, error = error) }
                }
            )
        }
    }

    fun toggleInventory(id: Int) {
        _state.update { s ->
            val newIds = if (id in s.selectedInventoryIds) {
                s.selectedInventoryIds - id
            } else {
                s.selectedInventoryIds + id
            }
            s.copy(selectedInventoryIds = newIds, hasGenerated = false, recipes = emptyList())
        }
    }

    fun selectAll() {
        _state.update { it.copy(selectedInventoryIds = emptySet(), hasGenerated = false, recipes = emptyList()) }
    }

    fun setCount(count: Int) {
        _state.update { it.copy(count = count, hasGenerated = false, recipes = emptyList()) }
    }

    fun toggleOnlyMakeable() {
        _state.update { it.copy(onlyMakeable = !it.onlyMakeable, hasGenerated = false, recipes = emptyList()) }
    }

    fun generate() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isGenerating = true, error = null, isFallback = false) }
            doGenerate(
                inventoryIds = s.selectedInventoryIds.toList(),
                count = s.count,
                includePartial = !s.onlyMakeable,
                isFallbackAttempt = false
            )
        }
    }

    private suspend fun doGenerate(
        inventoryIds: List<Int>,
        count: Int,
        includePartial: Boolean,
        isFallbackAttempt: Boolean
    ) {
        val request = RecipeGenerateRequest(
            inventoryIds = inventoryIds,
            count = count,
            includePartial = includePartial
        )
        handleApiResponse(
            call = { recipeService.generateRecipes(request) },
            onSuccess = { response ->
                if (response.recipes.isEmpty() && !isFallbackAttempt && !includePartial) {
                    // No fully-makeable recipes found – retry with partial matches as fallback
                    doGenerate(inventoryIds, count, includePartial = true, isFallbackAttempt = true)
                } else {
                    _state.update {
                        it.copy(
                            isGenerating = false,
                            hasGenerated = true,
                            isFallback = isFallbackAttempt && response.recipes.isNotEmpty(),
                            recipes = response.recipes,
                            inventoryProductCount = response.inventoryProductCount,
                            totalCandidates = response.totalCandidates
                        )
                    }
                }
            },
            getString = getString,
            onError = { error ->
                _state.update { it.copy(isGenerating = false, error = error) }
            }
        )
    }

    fun reset() {
        _state.update { it.copy(recipes = emptyList(), hasGenerated = false, error = null) }
    }
}
