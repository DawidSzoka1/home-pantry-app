package com.dawid.frontend.inventoryItem.controller

import com.google.gson.annotations.SerializedName

data class InventoryItem(
    val id: Int,
    val product: ProductDto,
    val quantity: String,
    val inventoryName: String,
    @SerializedName("unit_of_measure")
    val unitOfMeasure: String,
    @SerializedName("expiration_date")
    val expirationDate: String?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class ProductDto(
    val id: Int,
    val name: String,
    val brand: String,
    val barcode: String,
    val quantity: String,
    val nutriments: NutrimentsDto?,
    val allergens: List<AllergenDto>,
    val conversions: Map<String, Double>, // Mapuje Twoje {} conversions
    @SerializedName("servingSize")
    val servingSize: String,
    @SerializedName("servingSize_unit")
    val servingSizeUnit: String,
    @SerializedName("image_url")
    val imageUrl: String?
)

data class NutrimentsDto(
    val calories: String,
    val protein: String,
    val carbohydrates: String,
    val fat: String,
    val sugar: String,
    @SerializedName("saturated_fat")
    val saturatedFat: String,
    val salt: String,
    val sodium: String,
    @SerializedName("nutriscore_grade")
    val nutriScore: String?,
    @SerializedName("nova_group")
    val novaGroup: Int?
)

data class AllergenDto(
    val id: Int,
    val code: String,
    val name: String
)