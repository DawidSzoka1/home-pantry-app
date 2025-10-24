package com.dawid.frontend.recipe.client

import android.content.Context
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.recipe.service.RecipeService
import com.dawid.frontend.global.apiTools.createRetrofit

object RecipeApiClient {
    fun provideRecipeClient(context: Context): RecipeService {
        return createRetrofit(
            RequestConstants.RecipeApi.URL,
            context
        ).create(RecipeService::class.java)
    }
}