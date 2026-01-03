package com.dawid.frontend.inventoryItem.controller

import android.app.Application
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.inventoryItem.service.InventoryItemService

class InventoryItemViewModel(application: Application) :
    BasePaginatedViewModel<InventoryItem>(application) {

    override val pageSize = 20
    private val api = ApiProvider.create<InventoryItemService>()


    override suspend fun fetchData(page: Int, sort: String?, filter: Boolean?) =
        api.getAllPaginated(page, pageSize, sort, filter)

}