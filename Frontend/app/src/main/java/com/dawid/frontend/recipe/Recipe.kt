package com.dawid.frontend.recipe

import java.util.Date

data class Recipe(
    val id: String,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val isAvailable: Boolean?,
    val cook_time_minutes: Int?,
    val usage: Int?,
    val created_at: Date?,
    val last_used_at: Date?,
    val ingredients: List<Int>?,
)


data class RecipeDetails(
    val recipe: Recipe,
    //TODO add all needed fields
)