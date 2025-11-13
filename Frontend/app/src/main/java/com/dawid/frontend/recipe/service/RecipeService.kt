package com.dawid.frontend.recipe.service

import com.dawid.frontend.recipe.Recipe
import retrofit2.Response
import retrofit2.http.GET

interface RecipeService {

    @GET("recipes/")
    suspend fun getAllRecipes(): Response<List<Recipe>>

    @GET("recipes/{recipeId}")
    suspend fun getRecipe(): Response<Recipe>
}