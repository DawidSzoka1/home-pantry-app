package com.dawid.frontend.inventory.responseModel

import com.google.gson.annotations.SerializedName

data class Inventory (
    val id: String? = null,
    val name: String,
    val description: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("icon_name")
    val iconName: String = "home",
)