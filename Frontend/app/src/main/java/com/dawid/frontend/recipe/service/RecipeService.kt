package com.dawid.frontend.recipe.service

import com.dawid.frontend.recipe.Recipe
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface RecipeService {

    @GET("recipes/")
    suspend fun getAllRecipes(): Response<List<Recipe>>

    @GET("recipes/{id}/")
    suspend fun getRecipeById(@Path("id") recipeId: String): Response<Recipe>
}