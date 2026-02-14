package com.dawid.frontend.inventory.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventory.responseModel.InventoryLogResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface InventoryLogService {

    @GET("inventory-log/")
    suspend fun getInventoryLogs(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("change_type") changeType: String? = null,
        @Query("inventory") inventoryId: Int? = null,
        @Query("product") productId: Int? = null,
        @Query("recipe") recipeId: Int? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("ordering") ordering: String? = null,
    ): Response<PaginatedResponse<InventoryLogResponse>>
}
