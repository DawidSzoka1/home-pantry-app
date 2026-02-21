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
    val totalFat: Double? = null,
    val nutrition: NutritionInfo? = null,
    @SerializedName("can_make")
    val canMake: Boolean? = null,
    @SerializedName("missing_ingredients_count")
    val missingIngredientsCount: Int? = null,
    val availability: RecipeAvailability? = null
)

data class NutritionInfo(
    val servings: Int,
    val total: NutritionValues,
    @SerializedName("per_serving")
    val perServing: NutritionValues,
    val ingredients: List<IngredientNutrition> = emptyList(),
    @SerializedName("health_score")
    val healthScore: Int,
    @SerializedName("health_grade")
    val healthGrade: String
)

data class NutritionValues(
    @SerializedName("weight_grams")
    val weightGrams: String = "0",
    val calories: String = "0",
    val protein: String = "0",
    val fat: String = "0",
    @SerializedName("saturated_fat")
    val saturatedFat: String = "0",
    val carbohydrates: String = "0",
    val sugar: String = "0",
    val fiber: String = "0",
    val salt: String = "0"
)

data class IngredientNutrition(
    @SerializedName("ingredient_id")
    val ingredientId: Int,
    @SerializedName("product_id")
    val productId: Int,
    @SerializedName("product_name")
    val productName: String,
    val amount: String,
    val unit: String,
    @SerializedName("weight_grams")
    val weightGrams: String = "0",
    val calories: String = "0",
    val protein: String = "0",
    val fat: String = "0",
    @SerializedName("saturated_fat")
    val saturatedFat: String = "0",
    val carbohydrates: String = "0",
    val sugar: String = "0",
    val fiber: String = "0",
    val salt: String = "0"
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

data class RecipeAvailability(
    @SerializedName("can_make")
    val canMake: Boolean,
    @SerializedName("missing_ingredients_count")
    val missingIngredientsCount: Int,
    val ingredients: List<IngredientAvailability> = emptyList()
)

data class IngredientAvailability(
    @SerializedName("ingredient_id")
    val ingredientId: Int,
    @SerializedName("product_id")
    val productId: Int,
    @SerializedName("product_name")
    val productName: String,
    @SerializedName("required_amount")
    val requiredAmount: Double,
    @SerializedName("required_display")
    val requiredDisplay: String,
    @SerializedName("available_amount")
    val availableAmount: Double,
    @SerializedName("is_available")
    val isAvailable: Boolean,
    @SerializedName("missing_amount")
    val missingAmount: Double
)

data class RecipeGenerateRequest(
    @SerializedName("inventory_ids") val inventoryIds: List<Int>,
    val count: Int,
    @SerializedName("include_partial") val includePartial: Boolean = false
)

data class RecipeGenerateResponse(
    val recipes: List<Recipe>,
    @SerializedName("inventory_product_count") val inventoryProductCount: Int,
    @SerializedName("total_candidates") val totalCandidates: Int
)
