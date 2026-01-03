package com.dawid.frontend.inventoryItem.controller

import android.app.Application
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import retrofit2.Response

class InventoryItemViewModel(application: Application) :
    BasePaginatedViewModel<InventoryItem>(application) {

    override val pageSize = 20

    private val api = ApiProvider.create<InventoryItemService>()

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<InventoryItem>> {
        return api.getAllPaginated(
            page=page,
            ordering=ordering,
            filters=filters,
            search = search,
        )
    }



}