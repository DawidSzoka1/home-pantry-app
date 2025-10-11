package com.dawid.frontend.api.service.inventory

import com.dawid.frontend.api.responseModel.Inventory
import retrofit2.Response
import retrofit2.http.GET

interface InventoryService {
    @GET("")
    suspend fun getInventories(): Response<List<Inventory>>
}