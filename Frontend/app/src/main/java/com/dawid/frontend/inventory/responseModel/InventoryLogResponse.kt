package com.dawid.frontend.inventory.responseModel

import com.google.gson.annotations.SerializedName

data class InventoryLogResponse(
    val id: Int,
    @SerializedName("change_type")
    val changeType: String?,
    val product: LogProductResponse?,
    val inventory: LogInventoryResponse?,
    val recipe: LogRecipeResponse?,
    @SerializedName("quantity_change")
    val quantityChange: String?,
    @SerializedName("quantity_after")
    val quantityAfter: String?,
    @SerializedName("unit_of_measure")
    val unitOfMeasure: String?,
    @SerializedName("created_at")
    val createdAt: String?,
)

data class LogProductResponse(
    val id: Int,
    val name: String?,
    @SerializedName("image_url")
    val imageUrl: String?,
)

data class LogInventoryResponse(
    val id: Int,
    val name: String?,
    @SerializedName("icon_name")
    val iconName: String?,
)

data class LogRecipeResponse(
    val id: Int,
    val name: String?,
)
