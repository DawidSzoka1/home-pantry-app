package com.dawid.frontend.recipe.controller

import android.app.Application
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.views.details.BaseDetailsViewModel
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService

/**
 * ViewModel for Recipe details screen.
 * Extends BaseDetailsViewModel for consistent details loading.
 */
class RecipeDetailsViewModel(application: Application) :
    BaseDetailsViewModel<Recipe>(application) {

    private val api = ApiProvider.create<RecipeService>()

    /**
     * Fetches recipe details from API.
     */
    override suspend fun fetchItem(id: String) = api.getRecipe(id.toInt())

}
