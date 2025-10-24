package com.dawid.frontend.recipe

data class Recipe(
    val title: String,
    val shortDescription: String,
    val imageUrl: String,
    val isAvailable: Boolean
)