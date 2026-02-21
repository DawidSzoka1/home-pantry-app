package com.dawid.frontend.inventory.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.responseModel.InventoryStats
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface InventoryService {

    /**
     * Get all inventories (without pagination).
     */
    @GET("inventory/")
    suspend fun getInventories(): Response<List<Inventory>>

    /**
     * Get inventories with pagination and sorting support.
     *
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param ordering Sort field: name, -name, created_at, -created_at
     */
    @GET("inventory/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("ordering") ordering: String? = null,
        @Query("search") search: String? = null,
        @QueryMap filters: @JvmSuppressWildcards Map<String, Any?>,
    ): Response<PaginatedResponse<Inventory>>

    /**
     * Create a new inventory.
     */
    @POST("inventory/")
    suspend fun createInventory(@Body body: Inventory): Response<Inventory>

    /**
     * Update an existing inventory.
     */
    @PUT("inventory/{id}/")
    suspend fun updateInventory(
        @Path("id") id: Int,
        @Body body: Inventory
    ): Response<Inventory>

    /**
     * Get a single inventory by ID.
     */
    @GET("inventory/{id}/")
    suspend fun getInventory(@Path("id") id: Int): Response<Inventory>

    /**
     * Delete an inventory.
     */
    @DELETE("inventory/{id}/")
    suspend fun deleteInventory(@Path("id") id: Int): Response<Unit>

    /**
     * Get inventory statistics (summary, nutrition, top products, activity, nutriscore).
     */
    @GET("inventory/{id}/stats/")
    suspend fun getInventoryStats(@Path("id") id: Int): Response<InventoryStats>
}

/**
 * Inventory ordering options.
 */
object InventoryOrdering {
    const val NAME_ASC = "name"
    const val NAME_DESC = "-name"
    const val CREATED_AT_ASC = "created_at"
    const val CREATED_AT_DESC = "-created_at"
}
