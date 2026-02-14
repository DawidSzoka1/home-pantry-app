package com.dawid.frontend.macro.daily.addMeal.controller

import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.ProductDto
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.recipe.Recipe

/**
 * Represents either a product or recipe selection for meal logging.
 */
sealed class MealSelection {
    data class ProductSelection(val product: ProductDto) : MealSelection()
    data class RecipeSelection(val recipe: Recipe) : MealSelection()
}

/**
 * The active tab in the Add Meal screen.
 */
enum class AddMealTab { PRODUCTS, RECIPES, SCAN }

/**
 * State for the Add Meal screen.
 */
data class AddMealState(
    // Tab state
    val activeTab: AddMealTab = AddMealTab.PRODUCTS,

    // Preloaded data
    val isLoadingInitialData: Boolean = false,
    val inventoryProductMap: Map<Int, Pair<ProductDto, List<InventoryItem>>> = emptyMap(),
    val inventoryProducts: List<ProductDto> = emptyList(),
    val allRecipes: List<Recipe> = emptyList(),
    val filteredProducts: List<ProductDto> = emptyList(),
    val filteredRecipes: List<Recipe> = emptyList(),

    // Search queries
    val productSearchQuery: String = "",
    val recipeSearchQuery: String = "",

    // Scanner state
    val scannedProduct: ProductDto? = null,
    val isScanningLookup: Boolean = false,
    val scannerError: String? = null,

    // Selection & confirmation
    val selection: MealSelection? = null,
    val showConfirmation: Boolean = false,

    // Confirmation fields
    val amount: String = "",
    val selectedMealType: MealType = MealType.SNACK,
    val selectedUnit: String = "g",
    val availableUnits: Map<String, Double> = emptyMap(),
    val deductFromInventory: Boolean = true,

    // Inventory deduction
    val inventoryInstances: List<InventoryItem> = emptyList(),
    val selectedInventoryItemId: Int? = null,
    val isLoadingInstances: Boolean = false,

    // Nutrition preview (calculated client-side)
    val previewCalories: Double = 0.0,
    val previewProtein: Double = 0.0,
    val previewFat: Double = 0.0,
    val previewCarbs: Double = 0.0,

    // Submit state
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val error: String? = null
)
