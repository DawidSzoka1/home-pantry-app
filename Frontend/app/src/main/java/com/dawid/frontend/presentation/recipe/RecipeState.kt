package com.dawid.frontend.presentation.recipe

import com.dawid.frontend.model.recipe.Recipe

data class RecipeState(
    val data: List<Recipe> = emptyList()
)