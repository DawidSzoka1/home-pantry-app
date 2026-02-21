package com.dawid.frontend.macro

import com.google.gson.annotations.SerializedName

/**
 * User's macro goals.
 * Response from GET /user-goals/
 */
data class UserMacroGoals(
    val id: Int? = null,
    val user: Int? = null,
    @SerializedName("calorie_goal")
    val calorieGoal: Int = 2000,
    @SerializedName("carbohydrate_goal")
    val carbohydrateGoal: Int = 0,
    @SerializedName("protein_goal")
    val proteinGoal: Int = 100,
    @SerializedName("fat_goal")
    val fatGoal: Int = 0,
    @SerializedName("sugar_goal")
    val sugarGoal: Int = 0,
    @SerializedName("saturated_fat_goal")
    val saturatedFatGoal: Int = 0,
    @SerializedName("fiber_goal")
    val fiberGoal: Int = 0,
    @SerializedName("salt_goal")
    val saltGoal: Int = 0,
    @SerializedName("sodium_goal")
    val sodiumGoal: Int = 0,
    @SerializedName("caffeine_goal")
    val caffeineGoal: Int = 0,
    @SerializedName("cholesterol_goal")
    val cholesterolGoal: Int = 0
)

/**
 * Request body for creating/updating macro goals.
 */
data class UserMacroGoalsRequest(
    @SerializedName("calorie_goal")
    val calorieGoal: Int?,
    @SerializedName("carbohydrate_goal")
    val carbohydrateGoal: Int?,
    @SerializedName("protein_goal")
    val proteinGoal: Int?,
    @SerializedName("fat_goal")
    val fatGoal: Int?,
    @SerializedName("sugar_goal")
    val sugarGoal: Int? = null,
    @SerializedName("saturated_fat_goal")
    val saturatedFatGoal: Int? = null,
    @SerializedName("fiber_goal")
    val fiberGoal: Int? = null,
    @SerializedName("salt_goal")
    val saltGoal: Int? = null,
    @SerializedName("sodium_goal")
    val sodiumGoal: Int? = null,
    @SerializedName("caffeine_goal")
    val caffeineGoal: Int? = null,
    @SerializedName("cholesterol_goal")
    val cholesterolGoal: Int? = null
)

/**
 * Product details nested in DailyLog response.
 * From ProductListSerializer: id, name, quantity, image, image_url
 */
data class ProductDetails(
    val id: Int = 0,
    val name: String = "",
    val quantity: String? = null,
    val image: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null
)

/**
 * Single meal log entry.
 * Response from GET /daily-logs/
 */
data class DailyLog(
    val id: Int? = null,
    val user: Int? = null,
    val product: Int = 0,
    @SerializedName("amount_consumed")
    val amountConsumed: Double = 0.0,
    @SerializedName("meal_type")
    val mealType: String = "snack",
    @SerializedName("full_day_log")
    val fullDayLog: Int? = null,
    @SerializedName("consumed_calories")
    val consumedCalories: Double = 0.0,
    @SerializedName("consumed_protein")
    val consumedProtein: Double = 0.0,
    @SerializedName("consumed_carbohydrates")
    val consumedCarbohydrates: Double = 0.0,
    @SerializedName("consumed_fat")
    val consumedFat: Double = 0.0,
    @SerializedName("consumed_sugar")
    val consumedSugar: Double = 0.0,
    @SerializedName("consumed_saturated_fat")
    val consumedSaturatedFat: Double = 0.0,
    @SerializedName("consumed_fiber")
    val consumedFiber: Double = 0.0,
    @SerializedName("consumed_salt")
    val consumedSalt: Double = 0.0,
    @SerializedName("consumed_sodium")
    val consumedSodium: Double = 0.0,
    @SerializedName("consumed_caffeine")
    val consumedCaffeine: Double = 0.0,
    @SerializedName("consumed_cholesterol")
    val consumedCholesterol: Double = 0.0,
    @SerializedName("nutriscore_grade")
    val nutriscoreGrade: String? = null,
    @SerializedName("nova_group")
    val novaGroup: Int? = null,
    @SerializedName("product_details")
    val productDetails: ProductDetails? = null
)

/**
 * Request body for creating a daily log entry.
 */
data class DailyLogRequest(
    val product: Int,
    @SerializedName("amount_consumed")
    val amountConsumed: Double,
    @SerializedName("meal_type")
    val mealType: String,
    @SerializedName("inventory_item_id")
    val inventoryItemId: Int? = null
)

/**
 * Request body for logging a recipe as a meal.
 * Backend explodes recipe ingredients into individual DailyLog entries.
 */
data class LogRecipeRequest(
    @SerializedName("recipe_id")
    val recipeId: Int,
    @SerializedName("servings_consumed")
    val servingsConsumed: Double,
    @SerializedName("meal_type")
    val mealType: String,
    @SerializedName("deduct_from_inventory")
    val deductFromInventory: Boolean = true
)

/**
 * Full day summary with aggregated macro totals.
 * Response from GET /full-daily-log/
 */
data class FullDayLog(
    val id: Int? = null,
    val user: Int? = null,
    val date: String = "",
    @SerializedName("amount_consumed")
    val amountConsumed: Int = 0,
    @SerializedName("total_calories")
    val totalCalories: Double = 0.0,
    @SerializedName("total_protein")
    val totalProtein: Double = 0.0,
    @SerializedName("total_carbohydrates")
    val totalCarbohydrates: Double = 0.0,
    @SerializedName("total_fats")
    val totalFats: Double = 0.0,
    @SerializedName("total_sugar")
    val totalSugar: Double = 0.0,
    @SerializedName("total_saturated_fat")
    val totalSaturatedFat: Double = 0.0,
    @SerializedName("total_fiber")
    val totalFiber: Double = 0.0,
    @SerializedName("total_salt")
    val totalSalt: Double = 0.0,
    @SerializedName("total_sodium")
    val totalSodium: Double = 0.0,
    @SerializedName("total_caffeine")
    val totalCaffeine: Double = 0.0,
    @SerializedName("total_cholesterol")
    val totalCholesterol: Double = 0.0,
    @SerializedName("avg_nutriscore")
    val avgNutriscore: String? = null,
    @SerializedName("avg_nova_group")
    val avgNovaGroup: Double? = null,
    @SerializedName("daily_logs")
    val dailyLogs: List<DailyLog> = emptyList()
)

/**
 * Wrapper for custom endpoints that return {"data": ...}
 */
data class DataWrapper<T>(val data: T)

/**
 * Meal type enum matching backend choices.
 */
enum class MealType(val value: String) {
    BREAKFAST("breakfast"),
    LUNCH("lunch"),
    DINNER("dinner"),
    SNACK("snack")
}
