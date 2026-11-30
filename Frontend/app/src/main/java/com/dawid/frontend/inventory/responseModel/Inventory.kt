package com.dawid.frontend.inventory.responseModel

import com.google.gson.annotations.SerializedName

data class Inventory(
    val id: Int? = null,
    val name: String,
    @SerializedName("icon_name")
    val iconName: String = "home",
    @SerializedName("created_at")
    val createdAt: String? = null,
    val description: String? = null,
    val user: Int? = null
)

data class InventoryRequest(
    val name: String,
    @SerializedName("icon_name")
    val iconName: String = "home"
)
