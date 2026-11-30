package com.dawid.frontend.inventory.controller

import android.app.Application
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.FilterItem
import com.dawid.frontend.global.views.list.FilterSelectOption
import com.dawid.frontend.global.views.list.FilterType
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.inventory.responseModel.InventoryLogResponse
import com.dawid.frontend.inventory.service.InventoryLogService
import retrofit2.Response

class InventoryLogViewModel(
    application: Application,
) : BasePaginatedViewModel<InventoryLogResponse>(application) {

    private val inventoryLogService = ApiProvider.create<InventoryLogService>()

    override val pageSize: Int = RequestConstants.PAGE_SIZE

    init {
        initializeConfig()
    }

    override fun getDefaultSortConfig(): SortConfig = SortConfig(
        options = listOf(
            SortOption(key = "-created_at", labelResId = R.string.sort_newest),
            SortOption(key = "created_at", labelResId = R.string.sort_oldest),
        ),
        selectedKey = "-created_at"
    )

    override fun getDefaultFilterConfig(): FilterConfig = FilterConfig(
        items = listOf(
            FilterItem(
                key = "change_type",
                labelResId = R.string.filter_change_type,
                type = FilterType.SINGLE_SELECT,
                options = listOf(
                    FilterSelectOption(key = "ADDED", labelResId = R.string.log_type_added),
                    FilterSelectOption(key = "REMOVED", labelResId = R.string.log_type_removed),
                    FilterSelectOption(key = "INCREASED", labelResId = R.string.log_type_increased),
                    FilterSelectOption(key = "DECREASED", labelResId = R.string.log_type_decreased),
                    FilterSelectOption(key = "RECIPE_USED", labelResId = R.string.log_type_recipe_used),
                ),
                value = null
            )
        )
    )

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<InventoryLogResponse>> {
        return inventoryLogService.getInventoryLogs(
            page = page,
            pageSize = pageSize,
            changeType = filters["change_type"] as? String,
            ordering = ordering,
        )
    }
}
