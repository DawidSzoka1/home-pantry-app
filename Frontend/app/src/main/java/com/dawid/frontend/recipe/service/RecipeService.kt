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

    @GET("recipes/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("search") search: String? = null,
        @QueryMap filters: @JvmSuppressWildcards Map<String, Any?>,
        @Query("is_published") isPublished: Boolean? = null,
        @Query("ordering") ordering: String? = null
    ): Response<PaginatedResponse<Recipe>>

    @GET("recipes/")
    suspend fun searchByName(
        @Query("name") name: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PaginatedResponse<Recipe>>

    @GET("recipes/{id}/")
    suspend fun getRecipe(@Path("id") id: Int): Response<Recipe>

    @POST("recipes/")
    suspend fun createRecipe(@Body body: RecipeRequest): Response<Recipe>

    @POST("recipes/")
    suspend fun createRecipeWithIngredients(@Body body: RecipeCreateRequest): Response<Recipe>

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

    @PUT("recipes/{id}/")
    suspend fun updateRecipe(
        @Path("id") id: Int,
        @Body body: RecipeRequest
    ): Response<Recipe>

    @DELETE("recipes/{id}/")
    suspend fun deleteRecipe(@Path("id") id: Int): Response<Unit>

    @POST("recipes/generate/")
    suspend fun generateRecipes(@Body request: RecipeGenerateRequest): Response<RecipeGenerateResponse>

    @GET("recipes/recommend/")
    suspend fun getRecommendations(
        @Query("limit") limit: Int = 10,
        @Query("exclude_cooked") excludeCooked: Boolean = true
    ): Response<DataWrapper<List<Recipe>>>

    @GET("recipes/{id}/similar/")
    suspend fun getSimilarRecipes(
        @Path("id") id: Int,
        @Query("limit") limit: Int = 5
    ): Response<DataWrapper<List<Recipe>>>
}

object RecipeOrdering {
    const val NAME_ASC = "name"
    const val NAME_DESC = "-name"
    const val COOK_TIME_ASC = "cook_time_minutes"
    const val COOK_TIME_DESC = "-cook_time_minutes"
    const val LAST_USED_ASC = "last_used_at"
    const val LAST_USED_DESC = "-last_used_at"
}
