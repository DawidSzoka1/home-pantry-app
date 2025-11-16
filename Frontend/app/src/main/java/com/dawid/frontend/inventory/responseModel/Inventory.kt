package com.dawid.frontend.inventory.responseModel

data class Inventory (
    val id: String,
    val name: String,
    val description: String,
    val created_at: String? = null
)