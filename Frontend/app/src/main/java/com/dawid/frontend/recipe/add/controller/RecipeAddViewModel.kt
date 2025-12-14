package com.dawid.frontend.recipe.add.controller

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    fun updateUsage(newUsage: String) {
        _recipeAddState.update { it.copy(usage = newUsage) }
    }

    fun updateIsPublished(isPublished: Boolean) {
        _recipeAddState.update { it.copy(isPublished = isPublished) }
    }

    fun addIngredient(productId: Int?, name: String, amount: String, unit: String) {
        _recipeAddState.update { state ->
            state.copy(
                ingredients = state.ingredients + Ingredient(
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

    fun save() {
        val currentState = _recipeAddState.value

        // Przygotowanie danych dla API (konwersja String -> Int)
        val cookTimeInt = currentState.cookTime.toIntOrNull() ?: 0
        val usageInt = currentState.usage.toIntOrNull() ?: 0

        // Tu wywołaj metodę z repozytorium/API
        // repository.createRecipe(..., cookTime = cookTimeInt, usage = usageInt, isPublished = currentState.isPublished ...)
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
}