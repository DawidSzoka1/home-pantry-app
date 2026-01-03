package com.dawid.frontend.inventory.controller

import android.app.Application
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService

/**
 * ViewModel for Inventory list with pagination support.
 * Extends BasePaginatedViewModel for consistent pagination, sorting and filtering.
 */
class InventoryViewModel(application: Application) :
    BasePaginatedViewModel<Inventory>(application) {

    override val pageSize = 20
    private val api = ApiProvider.create<InventoryService>()

    /**
     * Fetches paginated inventory data from API.
     * Called by BasePaginatedViewModel for initial load and load more.
     */
    override suspend fun fetchData(page: Int, sort: String?, filter: Boolean?) =
        api.getAllPaginated(
            page = page,
            pageSize = pageSize,
            sort = sort?.ifEmpty { null },
            filter = filter
        )
}
