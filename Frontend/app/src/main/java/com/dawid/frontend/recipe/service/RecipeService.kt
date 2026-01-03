package com.dawid.frontend.recipe.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.recipe.Recipe
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeService {

    /**
     * Get recipes with pagination support.
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param sort Sort field (optional)
     * @param onlyAvailable Filter only available recipes (optional)
     */
    @GET("recipes/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort") sort: String? = null,
        @Query("only_available") onlyAvailable: Boolean? = null
    ): Response<PaginatedResponse<Recipe>>

    @PUT("recipes/{id}/")
    suspend fun update(@Path("id") id: String, @Body item: Recipe): Response<Recipe>

    @POST("recipes/")
    suspend fun create(@Body item: Recipe): Response<Recipe>

    @GET("recipes/{id}/")
    suspend fun getItemById(@Path("id") pk: String): Response<Recipe>
}