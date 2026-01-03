package com.dawid.frontend.recipe

import com.google.gson.annotations.SerializedName

/**
 * Recipe entity.
 */
data class Recipe(
    val id: Int? = null,
    val name: String,
    val description: String? = null,
    @SerializedName("cook_time_minutes")
    val cookTimeMinutes: Int? = null,
    @SerializedName("is_published")
    val isPublished: Boolean = false,
    @SerializedName("created_by")
    val createdBy: Int? = null,
    @SerializedName("last_used_at")
    val lastUsedAt: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val ingredients: List<Int>? = null
)

/**
 * Recipe create/update request.
 */
data class RecipeRequest(
    val name: String,
    val description: String? = null,
    @SerializedName("cook_time_minutes")
    val cookTimeMinutes: Int? = null,
    @SerializedName("is_published")
    val isPublished: Boolean = false
)

/**
 * Ingredient in a recipe.
 */
data class Ingredient(
    val id: Int? = null,
    @SerializedName("product")
    val productId: Int? = null,
    val product: com.dawid.frontend.inventoryItem.controller.ProductDto? = null,
    @SerializedName("recipe")
    val recipeId: Int? = null,
    val amount: Double,
    val unit: String
)

/**
 * Ingredient create/update request.
 */
data class IngredientRequest(
    @SerializedName("product")
    val productId: Int,
    @SerializedName("recipe")
    val recipeId: Int,
    val amount: Double,
    val unit: String
)
