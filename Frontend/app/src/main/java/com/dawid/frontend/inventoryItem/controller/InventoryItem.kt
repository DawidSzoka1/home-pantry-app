package com.dawid.frontend.inventoryItem.controller

import com.google.gson.annotations.SerializedName

data class InventoryItem(
    val id: Int? = null,
    val product: ProductDto? = null,
    @SerializedName("product_id")
    val productId: Int? = null,
    val inventory: Int? = null,
    val quantity: Double,
    @SerializedName("unit_of_measure")
    val unitOfMeasure: String? = null,
    @SerializedName("expiration_date")
    val expirationDate: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    val user: Int? = null,
    @Transient
    val instanceCount: Int = 1
)

data class InventoryItemCreateRequest(
    @SerializedName("product")
    val productId: Int,
    val inventory: Int,
    val quantity: Double,
    @SerializedName("unit_of_measure")
    val unitOfMeasure: String = "szt",
    @SerializedName("expiration_date")
    val expirationDate: String? = null
)

data class ProductImageDto(
    val id: Int,
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("image_type")
    val imageType: String,
    val order: Int,
)

data class ProductDto(
    val id: Int,
    val name: String?,
    val brand: String?,
    val barcode: String?,
    val quantity: String?,
    val nutriments: NutrimentsDto?,
    val allergens: List<AllergenDto>?,
    val conversions: Map<String, Double>?,
    @SerializedName("servingSize")
    val servingSize: Double?,
    @SerializedName("servingSize_unit")
    val servingSizeUnit: String?,
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("additional_images")
    val additionalImages: List<ProductImageDto> = emptyList(),
) {
    val displayName: String get() = name ?: ""
}

data class NutrimentsDto(
    val id: Int? = null,
    val calories: Double?,
    val carbohydrates: Double?,
    val protein: Double?,
    val sugar: Double?,
    val fat: Double?,
    @SerializedName("saturated_fat")
    val saturatedFat: Double?,
    val fiber: Double?,
    val salt: Double?,
    val sodium: Double?,
    val caffeine: Double?,
    val cholesterol: Double?,
    @SerializedName("nutriscore_grade")
    val nutriscoreGrade: String?,
    @SerializedName("nova_group")
    val novaGroup: Int?
)

data class AllergenDto(
    val id: Int,
    val code: String?,
    val name: String?
)
