package com.dawid.frontend.recipe.service

import com.dawid.frontend.recipe.Recipe
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecipeService {

    @GET("recipes/")
    suspend fun getAll(): Response<List<Recipe>>

    @PUT("recipes/{id}/")
    suspend fun update(@Path("id") id: String, @Body item: Recipe): Response<Recipe>

    @POST("recipes/")
    suspend fun create(@Body item: Recipe): Response<Recipe>

    @GET("recipes/{id}/")
    suspend fun getItemById(@Path("id") pk: String): Response<Recipe>
}