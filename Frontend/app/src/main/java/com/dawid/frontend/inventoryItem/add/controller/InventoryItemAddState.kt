package com.dawid.frontend.inventoryItem.add.controller

import android.net.Uri

data class InventoryItemAddState(
    val imageUri: Uri? = null,
    val name: String = "",
    val description: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fats: String = "",
    val expiryDate: String = "",
    val unit: String = "szt",
    val amount: String = "",
    val warehouse: String = "",
    val barcode: String = "",
    val productId: Int? = null,
)