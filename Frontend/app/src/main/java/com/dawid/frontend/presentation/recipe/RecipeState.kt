package com.dawid.frontend.presentation.recipe

import com.dawid.frontend.Recipe

data class RecipeState(
    val data: List<Recipe> = emptyList()
)