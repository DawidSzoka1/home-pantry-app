package com.dawid.frontend.recipe.add.controller

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.recipe.IngredientInlineRequest
import com.dawid.frontend.recipe.RecipeCreateRequest
import com.dawid.frontend.recipe.service.RecipeService
import com.dawid.frontend.unit.DefaultUnits
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InventoryItemDto(
    val id: String,
    val name: String,
    val quantity: Int,
    val inventoryName: String,
    val unit: String = "szt",
    val image: String? = null
)

data class IngredientSelectionState(
    val selectedProduct: InventoryItemDto? = null,
    val amount: String = "1",
    val unit: String = "szt"
)

/**
 * Data class for storing amount and unit per selected ingredient.
 */
data class IngredientAmountData(
    val amount: String = "1",
    val unit: String = "g"
)

/**
 * State for multi-select ingredient selection from inventory.
 */
data class MultiIngredientSelectionState(
    val selectedItems: Map<Int, InventoryItem> = emptyMap(),
    val itemAmounts: Map<Int, IngredientAmountData> = emptyMap(),
    val showAmountEditor: Boolean = false,
    val currentEditingItemId: Int? = null
)


class RecipeAddViewModel : ViewModel() {
    private val _recipeAddState = MutableStateFlow(RecipeAddState())
    val recipeAddState: StateFlow<RecipeAddState> = _recipeAddState.asStateFlow()

    fun updateName(newName: String) {
        _recipeAddState.update { it.copy(name = newName) }
    }

    fun updateDescription(newDesc: String) {
        _recipeAddState.update { it.copy(description = newDesc) }
    }

    // --- NOWE METODY ---

    fun updateCookTime(newTime: String) {
        // Opcjonalnie: Możesz tu dodać walidację, np. czy to tylko cyfry
        // if (newTime.all { it.isDigit() }) ...
        _recipeAddState.update { it.copy(cookTime = newTime) }
    }

    fun updateIsPublished(isPublished: Boolean) {
        _recipeAddState.update { it.copy(isPublished = isPublished) }
    }

    fun updateServings(servings: String) {
        _recipeAddState.update { it.copy(servings = servings) }
    }

    fun addIngredient(productId: Int?, name: String, amount: String, unit: String) {
        _recipeAddState.update { state ->
            state.copy(
                ingredients = state.ingredients + IngredientInput(
                    productId = productId,
                    name = name,
                    amount = amount,
                    unit = unit
                )
            )
        }
    }

    fun updateImage(uri: Uri?) {
        _recipeAddState.update { state ->
            state.copy(imageUri = uri)
        }
    }

    fun changeAmount(index: Int, new: String) {
        _recipeAddState.update { state ->
            val updated = state.ingredients.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(amount = new)
            }
            state.copy(ingredients = updated)
        }
    }

    fun deleteIngredient(index: Int) {
        _recipeAddState.update { state ->
            val updated = state.ingredients.toMutableList()
            if (index in updated.indices) {
                updated.removeAt(index)
            }
            state.copy(ingredients = updated)
        }
    }

    /**
     * Save the recipe to the backend.
     * Creates recipe with ingredients in a single request.
     */
    fun save() {
        val currentState = _recipeAddState.value

        // Validation
        if (currentState.name.isBlank()) {
            _recipeAddState.update { it.copy(saveError = "Recipe name is required") }
            return
        }

        viewModelScope.launch {
            _recipeAddState.update { it.copy(isSaving = true, saveError = null) }

            try {
                val recipeService = ApiProvider.create<RecipeService>()

                // Prepare ingredients for API
                val ingredientsRequest = currentState.ingredients
                    .filter { it.productId != null }
                    .map { ingredient ->
                        val unitId = DefaultUnits.defaultList
                            .find { it.abbreviation == ingredient.unit }?.id
                            ?: DefaultUnits.GRAM.id
                        IngredientInlineRequest(
                            productId = ingredient.productId!!,
                            amount = ingredient.amount.toDoubleOrNull() ?: 1.0,
                            unitId = unitId
                        )
                    }

                // Create request
                val request = RecipeCreateRequest(
                    name = currentState.name,
                    description = currentState.description.ifBlank { null },
                    cookTimeMinutes = currentState.cookTime.toIntOrNull(),
                    servings = currentState.servings.toIntOrNull(),
                    isPublished = currentState.isPublished,
                    ingredients = ingredientsRequest.ifEmpty { null }
                )

                // Call API
                val response = recipeService.createRecipeWithIngredients(request)

                if (response.isSuccessful) {
                    val savedRecipe = response.body()
                    _recipeAddState.update {
                        it.copy(
                            isSaving = false,
                            saveSuccess = true,
                            savedRecipeId = savedRecipe?.id
                        )
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    _recipeAddState.update {
                        it.copy(
                            isSaving = false,
                            saveError = "Failed to save recipe: $errorBody"
                        )
                    }
                }
            } catch (e: Exception) {
                _recipeAddState.update {
                    it.copy(
                        isSaving = false,
                        saveError = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Clear save error state.
     */
    fun clearSaveError() {
        _recipeAddState.update { it.copy(saveError = null) }
    }

    /**
     * Reset form after successful save.
     */
    fun resetForm() {
        _recipeAddState.value = RecipeAddState()
    }


    private val _searchResults = MutableStateFlow<List<InventoryItemDto>>(emptyList())
    val searchResults: StateFlow<List<InventoryItemDto>> = _searchResults.asStateFlow()

    // Loading state dla wyszukiwarki
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Job do obsługi Debounce (anulowania poprzedniego zapytania)
    private var searchJob: Job? = null

    fun searchProducts(query: String) {
        // 1. Anuluj poprzednie zapytanie jeśli użytkownik nadal pisze
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        // 2. Uruchom nowe z opóźnieniem
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(500) // Czekamy 500ms. Jeśli user coś wpisze, ten blok się anuluje (linia wyżej)

            try {
                // TUTAJ: Wywołanie Twojego Repository / API
                // val results = repository.searchInventoryItems(query)

                // Symulacja danych na potrzeby przykładu:
                val mockResults = listOf(
                    InventoryItemDto("1", "Mleko $query", 5, "Lodówka"),
                    InventoryItemDto("2", "Mąka $query", 1, "Szafka"),
                    InventoryItemDto("3", "Masło", 2, "Lodówka")
                ).filter { it.name.contains(query, ignoreCase = true) || it.inventoryName.contains(query, ignoreCase = true) }

                _searchResults.value = mockResults
            } catch (e: Exception) {
                // obsługa błędu
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    // Metoda do czyszczenia po zamknięciu dialogu
    fun clearSearch() {
        _searchResults.value = emptyList()
        searchJob?.cancel()
    }

    private val _ingredientSelectionState = MutableStateFlow(IngredientSelectionState())
    val ingredientSelectionState = _ingredientSelectionState.asStateFlow()

    fun selectProductForAddition(product: InventoryItemDto) {
        _ingredientSelectionState.update {
            it.copy(
                selectedProduct = product,
                unit = product.unit, // Domyślna jednostka z produktu
                amount = "" // Resetujemy ilość
            )
        }
    }

    fun updateSelectionAmount(amount: String) {
        _ingredientSelectionState.update { it.copy(amount = amount) }
    }

    fun updateSelectionUnit(unit: String) {
        _ingredientSelectionState.update { it.copy(unit = unit) }
    }

    fun clearSelection() {
        _ingredientSelectionState.value = IngredientSelectionState() // Reset
    }

    // ===== MULTI-SELECT INGREDIENT SELECTION =====

    private val _multiSelectionState = MutableStateFlow(MultiIngredientSelectionState())
    val multiSelectionState: StateFlow<MultiIngredientSelectionState> = _multiSelectionState.asStateFlow()

    /**
     * Toggle selection of an inventory item.
     * When selected, initializes with default amount and first available unit.
     */
    fun toggleItemSelection(item: InventoryItem) {
        _multiSelectionState.update { state ->
            val itemId = item.id ?: return@update state
            val newSelected = state.selectedItems.toMutableMap()
            val newAmounts = state.itemAmounts.toMutableMap()

            if (newSelected.containsKey(itemId)) {
                newSelected.remove(itemId)
                newAmounts.remove(itemId)
            } else {
                newSelected[itemId] = item
                // Initialize with default amount and unit from product conversions
                val defaultUnit = getDefaultUnitForProduct(item)
                newAmounts[itemId] = IngredientAmountData(amount = "1", unit = defaultUnit)
            }
            state.copy(selectedItems = newSelected, itemAmounts = newAmounts)
        }
    }

    /**
     * Get default unit for a product based on its conversions.
     */
    private fun getDefaultUnitForProduct(item: InventoryItem): String {
        val conversions = item.product?.conversions
        return if (!conversions.isNullOrEmpty()) {
            conversions.keys.firstOrNull() ?: "g"
        } else {
            "g"
        }
    }

    /**
     * Get available units for a product.
     */
    fun getAvailableUnitsForProduct(item: InventoryItem): List<String> {
        val conversions = item.product?.conversions
        return if (!conversions.isNullOrEmpty()) {
            conversions.keys.toList()
        } else {
            listOf("g", "kg", "ml", "l", "szt")
        }
    }

    /**
     * Update amount for a specific selected item.
     */
    fun updateItemAmount(itemId: Int, amount: String) {
        _multiSelectionState.update { state ->
            val newAmounts = state.itemAmounts.toMutableMap()
            val current = newAmounts[itemId] ?: IngredientAmountData()
            newAmounts[itemId] = current.copy(amount = amount)
            state.copy(itemAmounts = newAmounts)
        }
    }

    /**
     * Update unit for a specific selected item.
     */
    fun updateItemUnit(itemId: Int, unit: String) {
        _multiSelectionState.update { state ->
            val newAmounts = state.itemAmounts.toMutableMap()
            val current = newAmounts[itemId] ?: IngredientAmountData()
            newAmounts[itemId] = current.copy(unit = unit)
            state.copy(itemAmounts = newAmounts)
        }
    }

    /**
     * Show amount editor for a specific item.
     */
    fun showAmountEditorForItem(itemId: Int) {
        _multiSelectionState.update { it.copy(showAmountEditor = true, currentEditingItemId = itemId) }
    }

    /**
     * Hide amount editor.
     */
    fun hideAmountEditor() {
        _multiSelectionState.update { it.copy(showAmountEditor = false, currentEditingItemId = null) }
    }

    /**
     * Get set of selected item IDs for UI state.
     */
    fun getSelectedItemIds(): Set<Int> {
        return _multiSelectionState.value.selectedItems.keys
    }

    /**
     * Add all selected items as ingredients with their configured amounts and units.
     */
    fun addSelectedItemsAsIngredients() {
        val state = _multiSelectionState.value
        state.selectedItems.forEach { (itemId, item) ->
            val productId = item.product?.id
            val name = item.product?.name ?: ""
            val amountData = state.itemAmounts[itemId] ?: IngredientAmountData()
            addIngredient(productId, name, amountData.amount, amountData.unit)
        }
        clearMultiSelection()
    }

    /**
     * Clear multi-selection state.
     */
    fun clearMultiSelection() {
        _multiSelectionState.value = MultiIngredientSelectionState()
    }
}