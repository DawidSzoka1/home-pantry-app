package com.dawid.frontend.recipe

import com.dawid.frontend.unit.Unit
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
    val servings: Int? = null,
    @SerializedName("is_published")
    val isPublished: Boolean = false,
    @SerializedName("created_by")
    val createdBy: Int? = null,
    @SerializedName("last_used_at")
    val lastUsedAt: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val ingredients: List<Ingredient>? = null,
    @SerializedName("total_calories")
    val totalCalories: Double? = null,
    @SerializedName("total_protein")
    val totalProtein: Double? = null,
    @SerializedName("total_carbs")
    val totalCarbs: Double? = null,
    @SerializedName("total_fat")
    val totalFat: Double? = null
)

/**
 * Recipe create/update request (basic, without ingredients).
 */
data class RecipeRequest(
    val name: String,
    val description: String? = null,
    @SerializedName("cook_time_minutes")
    val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    @SerializedName("is_published")
    val isPublished: Boolean = false
)

/**
 * Recipe create request with ingredients inline.
 * This allows creating a recipe with all its ingredients in a single request.
 */
data class RecipeCreateRequest(
    val name: String,
    val description: String? = null,
    @SerializedName("cook_time_minutes")
    val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    @SerializedName("is_published")
    val isPublished: Boolean = false,
    val ingredients: List<IngredientInlineRequest>? = null
)

/**
 * Ingredient for inline creation with recipe.
 */
data class IngredientInlineRequest(
    @SerializedName("product")
    val productId: Int,
    val amount: Double,
    @SerializedName("unit_id")
    val unitId: Int
)

/**
 * Lightweight product info nested in ingredient responses.
 * Matches backend ProductListSerializer fields.
 */
data class ProductSummary(
    val id: Int,
    val name: String,
    val quantity: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null
)

/**
 * Ingredient in a recipe (read model).
 * Backend returns: {"id", "amount", "unit": {nested}, "product": int FK, "product_details": {nested}}
 */
data class Ingredient(
    val id: Int? = null,
    @SerializedName("product")
    val productId: Int? = null,
    @SerializedName("product_details")
    val productDetails: ProductSummary? = null,
    @SerializedName("recipe")
    val recipeId: Int? = null,
    val amount: Double,
    val unit: Unit? = null
)

/**
 * Ingredient create/update request.
 * Backend expects unit_id (int PK) for writes.
 */
data class IngredientRequest(
    @SerializedName("product")
    val productId: Int,
    @SerializedName("recipe")
    val recipeId: Int,
    val amount: Double,
    @SerializedName("unit_id")
    val unitId: Int
)
