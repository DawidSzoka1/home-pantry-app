package com.dawid.frontend.inventory.responseModel

data class Inventory (
    val name: String,
    val description: String,
    val createdAt: String? = null
)