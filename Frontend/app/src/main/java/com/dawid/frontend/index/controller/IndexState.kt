package com.dawid.frontend.index.controller

import com.dawid.frontend.recipe.Recipe

data class IndexState(
    val isLoadingRecommendations: Boolean = false,
    val recommendations: List<Recipe> = emptyList(),
    val error: String? = null
)
