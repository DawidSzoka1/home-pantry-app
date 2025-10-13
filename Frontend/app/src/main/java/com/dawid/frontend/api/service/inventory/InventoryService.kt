package com.dawid.frontend.api.service.inventory

import com.dawid.frontend.api.responseModel.Inventory
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface InventoryService {
    @GET("")
    suspend fun getInventories(): Response<List<Inventory>>

    @POST("")
    suspend fun createInventory(): Response<Inventory>

    @PUT("")
    suspend fun updateInventory(@Body body: Inventory): Response<Inventory>

}