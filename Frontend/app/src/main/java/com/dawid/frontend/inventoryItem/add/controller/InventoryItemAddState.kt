package com.dawid.frontend.inventoryItem.add.controller

import com.dawid.frontend.inventory.responseModel.Inventory

data class InventoryItemAddState(
    val name: String = "",
    val brand: String = "",
    val barcode: String = "",
    val productId: Int? = null,
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fats: String = "",
    val expiryDate: String = "",
    val expiryDateMillis: Long? = null,
    val quantity: String = "",
    val unit: String = "szt",
    val selectedInventoryId: Int? = null,
    val inventories: List<Inventory> = emptyList(),
    val isLoading: Boolean = false,
    val isLookingUp: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
)
