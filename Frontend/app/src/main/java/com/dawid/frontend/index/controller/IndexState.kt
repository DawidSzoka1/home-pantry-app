package com.dawid.frontend.index.controller

import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.recipe.Recipe

data class IndexState(
    // Recommendations
    val isLoadingRecommendations: Boolean = false,
    val recommendations: List<Recipe> = emptyList(),

    // Today's macro
    val isLoadingMacro: Boolean = false,
    val hasGoals: Boolean = false,
    val calorieGoal: Int = 0,
    val proteinGoal: Int = 0,
    val fatGoal: Int = 0,
    val carbGoal: Int = 0,
    val caloriesConsumed: Int = 0,
    val proteinConsumed: Int = 0,
    val fatConsumed: Int = 0,
    val carbConsumed: Int = 0,

    // Expiring products
    val isLoadingExpiring: Boolean = false,
    val expiringItems: List<InventoryItem> = emptyList(),
    val expiringCount: Int = 0,

    val error: String? = null
)
