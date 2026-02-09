package com.dawid.frontend.recipe.add.controller

import android.net.Uri

/**
 * Input data for an ingredient in recipe form.
 * This is the UI representation before sending to API.
 */
data class IngredientInput(
    val productId: Int? = null,
    val name: String = "",
    val amount: String = "",
    val unit: String = ""
)

/**
 * State for recipe creation form.
 */
data class RecipeAddState(
    val name: String = "",
    val description: String = "",
    val cookTime: String = "",
    val servings: String = "",
    val isPublished: Boolean = false,
    val ingredients: List<IngredientInput> = emptyList(),
    val imageUri: Uri? = null,
    // Save operation state
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveError: String? = null,
    val savedRecipeId: Int? = null
)