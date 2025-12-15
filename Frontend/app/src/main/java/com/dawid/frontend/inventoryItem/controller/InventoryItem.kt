package com.dawid.frontend.inventoryItem.controller

import com.google.gson.annotations.SerializedName

data class InventoryItem(
    val id: String = "",
    val name: String = "",
    val quantity: String = "",
    val inventory: String = "",
    val image: String? = null,
    val productId: String? = null,
    @SerializedName("unit_of_measure")
    val unit: String,
)
