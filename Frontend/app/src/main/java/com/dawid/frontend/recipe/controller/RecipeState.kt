package com.dawid.frontend.recipe.controller

import com.dawid.frontend.recipe.Recipe

data class RecipeState(
    val data: List<Recipe> = emptyList(),
    val needRefresh: Boolean = true,
    val isEmpty: Boolean = true,
    val selectedSort: String = "",
    val recipeDetails: Recipe? = null,
)
