package com.dawid.frontend.recipe.add.controller

import android.net.Uri


data class Ingredient(
    val name: String = "",
    val amount: String = ""
)

data class RecipeAddState(
    val name: String = "",
    val description: String = "",
    var ingredients: List<Ingredient> = emptyList(),
    val imageUri: Uri? = null,
)