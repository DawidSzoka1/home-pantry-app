package com.dawid.frontend.recipe.controller

import com.dawid.frontend.global.repository.RepositoryClass
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.Flow

class RecipeRepository(
    networkCheck: suspend () -> Boolean,
    getString: suspend (Int) -> String,
    private val api: RecipeService,
) : RepositoryClass<Recipe>(networkCheck, getString) {
    override fun getAll(): Flow<List<Recipe>> {
        TODO("Not yet implemented")
    }

    override fun add(item: Recipe) {
        TODO("Not yet implemented")
    }

    override fun sync() {
        TODO("Not yet implemented")
    }
}