package com.dawid.frontend.inventoryItem.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.InventoryItemCreateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface InventoryItemService {

    /**
     * Get all inventory items with full product details for meal logging.
     * Uses for_meal=true to get nutriments and brand in the product data.
     */
    @GET("inventory-item/")
    suspend fun getAllForMealLog(
        @Query("page_size") pageSize: Int = 200,
        @Query("for_meal") forMeal: Boolean = true
    ): Response<PaginatedResponse<InventoryItem>>

    /**
     * Get all inventory items (without pagination).
     */
    @GET("inventory-item/")
    suspend fun getInventoryItems(): Response<List<InventoryItem>>

    /**
     * Get inventory items with pagination, filtering and sorting.
     *
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param inventoryId Filter by inventory ID
     * @param ordering Sort field (e.g., "expiration_date", "-updated_at")
     */
    @GET("inventory-item/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("inventory") inventoryId: Int? = null,
        @Query("ordering") ordering: String? = null,
        @Query("search") search: String? = null,
        @QueryMap filters: @JvmSuppressWildcards Map<String, Any?>,
    ): Response<PaginatedResponse<InventoryItem>>

    /**
     * Get inventory items filtered by inventory ID.
     */
    @GET("inventory-item/")
    suspend fun getByInventory(
        @Query("inventory") inventoryId: Int
    ): Response<List<InventoryItem>>

    /**
     * Create a new inventory item.
     */
    @POST("inventory-item/")
    suspend fun createInventoryItem(
        @Body body: InventoryItemCreateRequest
    ): Response<InventoryItem>

    /**
     * Update an existing inventory item.
     */
    @PUT("inventory-item/{id}/")
    suspend fun updateInventoryItem(
        @Path("id") id: Int,
        @Body body: InventoryItem
    ): Response<InventoryItem>

    /**
     * Get a single inventory item by ID.
     */
    @GET("inventory-item/{id}/")
    suspend fun getInventoryItem(@Path("id") id: Int): Response<InventoryItem>

    /**
     * Delete an inventory item.
     */
    @DELETE("inventory-item/{id}/")
    suspend fun deleteInventoryItem(@Path("id") id: Int): Response<Unit>
}

/**
 * Inventory item ordering options.
 */
object InventoryItemOrdering {
    const val EXPIRATION_DATE_ASC = "expiration_date"
    const val EXPIRATION_DATE_DESC = "-expiration_date"
    const val UPDATED_AT_ASC = "updated_at"
    const val UPDATED_AT_DESC = "-updated_at"
    const val QUANTITY_ASC = "quantity"
    const val QUANTITY_DESC = "-quantity"
}
