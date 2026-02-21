package com.dawid.frontend.inventory.responseModel

import com.google.gson.annotations.SerializedName

data class InventoryStats(
    val summary: InventoryStatsSummary,
    @SerializedName("nutrition_estimate")
    val nutritionEstimate: NutritionEstimate,
    @SerializedName("top_products")
    val topProducts: List<TopProduct>,
    val activity: InventoryActivity,
    @SerializedName("nutriscore_distribution")
    val nutriscoreDistribution: Map<String, Int>
)

data class InventoryStatsSummary(
    @SerializedName("total_items")
    val totalItems: Int,
    @SerializedName("unique_products")
    val uniqueProducts: Int,
    @SerializedName("expired_count")
    val expiredCount: Int,
    @SerializedName("expiring_soon_count")
    val expiringSoonCount: Int,
    @SerializedName("earliest_expiration")
    val earliestExpiration: String?,
    @SerializedName("nearest_expiring_product")
    val nearestExpiringProduct: String?
)

data class NutritionEstimate(
    @SerializedName("total_calories")
    val totalCalories: String?,
    @SerializedName("total_protein")
    val totalProtein: String?,
    @SerializedName("total_fat")
    val totalFat: String?,
    @SerializedName("total_carbohydrates")
    val totalCarbohydrates: String?
)

data class TopProduct(
    @SerializedName("product_id")
    val productId: Int,
    @SerializedName("product_name")
    val productName: String?,
    @SerializedName("item_count")
    val itemCount: Int,
    @SerializedName("total_quantity")
    val totalQuantity: String?,
    val unit: String?
)

data class InventoryActivity(
    @SerializedName("items_added_last_30_days")
    val itemsAddedLast30Days: Int,
    @SerializedName("items_removed_last_30_days")
    val itemsRemovedLast30Days: Int,
    @SerializedName("recipes_used_last_30_days")
    val recipesUsedLast30Days: Int,
    @SerializedName("last_activity_date")
    val lastActivityDate: String?
)
