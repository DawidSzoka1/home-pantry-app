package com.dawid.frontend.inventory.controller

import android.app.Application
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import retrofit2.Response

/**
 * ViewModel for Inventory list with pagination support.
 * Extends BasePaginatedViewModel for consistent pagination, sorting and filtering.
 */
class InventoryViewModel(application: Application) :
    BasePaginatedViewModel<Inventory>(application) {

    override val pageSize = 20

    private val api = ApiProvider.create<InventoryService>()

    init {
        initializeConfig()
    }

    override fun getDefaultSortConfig(): SortConfig = SortConfig(
        options = listOf(
            SortOption(key = "name", labelResId = R.string.sort_name_asc),
            SortOption(key = "-name", labelResId = R.string.sort_name_desc),
            SortOption(key = "-created_at", labelResId = R.string.created_at_desc),
            SortOption(key = "created_at", labelResId = R.string.created_at_asc)
        ),
        selectedKey = "name"
    )

    override fun getDefaultFilterConfig(): FilterConfig = FilterConfig(
        items = emptyList()
    )

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<Inventory>> {
        return api.getAllPaginated(
            page = page,
            ordering = ordering,
            filters = filters.filterValues { it != null && it != false },
            search = search
        )
    }
}
