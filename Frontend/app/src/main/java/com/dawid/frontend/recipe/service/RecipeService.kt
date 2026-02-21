package com.dawid.frontend.recipe.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.macro.DataWrapper
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.RecipeCreateRequest
import com.dawid.frontend.recipe.RecipeGenerateRequest
import com.dawid.frontend.recipe.RecipeGenerateResponse
import com.dawid.frontend.recipe.RecipeRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface RecipeService {

    /**
     * Get recipes with pagination, filtering and sorting.
     *
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param name Filter by recipe name (partial match)
     * @param isPublished Filter by published status
     * @param ordering Sort field (e.g., "name", "-cook_time_minutes")
     */
    @GET("recipes/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("search") search: String? = null,
        @QueryMap filters: @JvmSuppressWildcards Map<String, Any?>,
        @Query("is_published") isPublished: Boolean? = null,
        @Query("ordering") ordering: String? = null
    ): Response<PaginatedResponse<Recipe>>

    /**
     * Search recipes by name.
     */
    @GET("recipes/")
    suspend fun searchByName(
        @Query("name") name: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PaginatedResponse<Recipe>>

    /**
     * Get a single recipe by ID.
     */
    @GET("recipes/{id}/")
    suspend fun getRecipe(@Path("id") id: Int): Response<Recipe>

    /**
     * Create a new recipe (basic, without ingredients).
     */
    @POST("recipes/")
    suspend fun createRecipe(@Body body: RecipeRequest): Response<Recipe>

    /**
     * Create a new recipe with ingredients inline.
     * This is the preferred method for creating recipes with all data at once.
     */
    @POST("recipes/")
    suspend fun createRecipeWithIngredients(@Body body: RecipeCreateRequest): Response<Recipe>

    /**
     * Create a new recipe with image (multipart).
     * Use this when uploading an image along with recipe data.
     */
    @Multipart
    @POST("recipes/")
    suspend fun createRecipeWithImage(
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("cook_time_minutes") cookTimeMinutes: RequestBody?,
        @Part("servings") servings: RequestBody?,
        @Part("is_published") isPublished: RequestBody,
        @Part("ingredients") ingredients: RequestBody?,
        @Part image: MultipartBody.Part?
    ): Response<Recipe>

    /**
     * Update an existing recipe.
     */
    @PUT("recipes/{id}/")
    suspend fun updateRecipe(
        @Path("id") id: Int,
        @Body body: RecipeRequest
    ): Response<Recipe>

    /**
     * Delete a recipe.
     */
    @DELETE("recipes/{id}/")
    suspend fun deleteRecipe(@Path("id") id: Int): Response<Unit>

    /**
     * Generate recipes from selected inventories using algorithmic scoring.
     */
    @POST("recipes/generate/")
    suspend fun generateRecipes(@Body request: RecipeGenerateRequest): Response<RecipeGenerateResponse>

    /**
     * Get personalized recipe recommendations.
     */
    @GET("recipes/recommend/")
    suspend fun getRecommendations(
        @Query("limit") limit: Int = 10,
        @Query("exclude_cooked") excludeCooked: Boolean = true
    ): Response<DataWrapper<List<Recipe>>>

    /**
     * Get recipes similar to a given recipe.
     */
    @GET("recipes/{id}/similar/")
    suspend fun getSimilarRecipes(
        @Path("id") id: Int,
        @Query("limit") limit: Int = 5
    ): Response<DataWrapper<List<Recipe>>>
}

/**
 * Recipe ordering options.
 */
object RecipeOrdering {
    const val NAME_ASC = "name"
    const val NAME_DESC = "-name"
    const val COOK_TIME_ASC = "cook_time_minutes"
    const val COOK_TIME_DESC = "-cook_time_minutes"
    const val LAST_USED_ASC = "last_used_at"
    const val LAST_USED_DESC = "-last_used_at"
}
