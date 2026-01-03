package com.dawid.frontend.inventory.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import retrofit2.http.Path

interface InventoryService {
    @GET("inventory/")
    suspend fun getInventories(): Response<List<Inventory>>

    /**
     * Get inventories with pagination support.
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param sort Sort field (optional)
     * @param filter Filter flag (optional)
     */
    @GET("inventory/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort") sort: String? = null,
        @Query("filter") filter: Boolean? = null
    ): Response<PaginatedResponse<Inventory>>

    @POST("inventory/")
    suspend fun createInventory(@Body body: Inventory): Response<Inventory>

    @PUT("inventory/{id}/")
    suspend fun updateInventory(@Path("id") id: String, @Body body: Inventory): Response<Inventory>

    @GET("inventory/{id}/")
    suspend fun getInventory(@Path("id") id: String): Response<Inventory>

    @GET("inventory-item/")
    suspend fun getInventoryItems(@Query("inventory") inventoryId: String): List<InventoryItem>

}