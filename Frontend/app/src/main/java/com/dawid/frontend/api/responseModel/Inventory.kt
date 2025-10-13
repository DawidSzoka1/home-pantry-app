package com.dawid.frontend.api.responseModel

data class Inventory (
    val name: String,
    val description: String,
    val createdAt: String? = null
)