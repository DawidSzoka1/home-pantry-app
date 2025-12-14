package com.dawid.frontend.recipe.add.controller

import android.net.Uri


data class Ingredient(
    val productId: Int? = null,
    val name: String = "",   // To będzie mapowane na 'Product' w Django
    val amount: String = "", // To mapowane na 'amount' (Decimal)
    val unit: String = ""
)

data class ProductDto(
    val id: Int,
    val name: String,
    val defaultUnit: String = "szt"
)

data class RecipeAddState(
    val name: String = "",
    val description: String = "",
    val cookTime: String = "", // String, bo wpisujemy w TextField
    val usage: String = "",    // String, bo wpisujemy w TextField
    val isPublished: Boolean = false,
    var ingredients: List<Ingredient> = emptyList(),
    val imageUri: Uri? = null,
)