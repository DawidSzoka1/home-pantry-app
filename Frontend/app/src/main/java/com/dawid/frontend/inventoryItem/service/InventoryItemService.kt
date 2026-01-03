package com.dawid.frontend.inventoryItem.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryItemService {
    @GET("inventory-item/")
    suspend fun getInventories(): Response<List<InventoryItem>>

    /**
     * Get inventories with pagination support.
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     */
    @GET("inventory-item/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort") sort: String? = null,
        @Query("filter") filter: Boolean? = null
    ): Response<PaginatedResponse<InventoryItem>>

    @POST("inventory-item/")
    suspend fun createInventoryItem(@Body body: InventoryItem): Response<InventoryItem>

    @PUT("inventory-item/{id}/")
    suspend fun updateInventoryItem(@Path("id") id: String, @Body body: InventoryItem): Response<InventoryItem>

    @GET("inventory-item/{id}/")
    suspend fun getInventoryItem(@Path("id") id: String): Response<InventoryItem>

}