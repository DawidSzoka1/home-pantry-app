package com.dawid.frontend.recipe.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.recipe.Ingredient
import com.dawid.frontend.recipe.IngredientRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface IngredientService {

    @GET("ingredients/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("recipe") recipeId: Int? = null
    ): Response<PaginatedResponse<Ingredient>>

    @GET("ingredients/")
    suspend fun getByRecipe(
        @Query("recipe") recipeId: Int
    ): Response<PaginatedResponse<Ingredient>>

    @GET("ingredients/{id}/")
    suspend fun getIngredient(@Path("id") id: Int): Response<Ingredient>

    @POST("ingredients/")
    suspend fun createIngredient(@Body body: IngredientRequest): Response<Ingredient>

    @PUT("ingredients/{id}/")
    suspend fun updateIngredient(
        @Path("id") id: Int,
        @Body body: IngredientRequest
    ): Response<Ingredient>

    @DELETE("ingredients/{id}/")
    suspend fun deleteIngredient(@Path("id") id: Int): Response<Unit>
}
