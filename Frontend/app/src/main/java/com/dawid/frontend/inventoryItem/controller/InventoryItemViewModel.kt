package com.dawid.frontend.inventoryItem.controller

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.state.ListState
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.FilterItem
import com.dawid.frontend.global.views.list.FilterType
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import retrofit2.Response

/**
 * ViewModel for InventoryItem list with pagination support.
 */
class InventoryItemViewModel(application: Application) :
    BasePaginatedViewModel<InventoryItem>(application) {

    override val pageSize = 20

    private val api = ApiProvider.create<InventoryItemService>()

    /**
     * Grouped state that merges inventory items by productId.
     * Shows one card per product with total quantity and earliest expiry date.
     */
    val groupedUiState: StateFlow<ListState<InventoryItem>> = _uiState.map { state ->
        val grouped = state.items
            .groupBy { it.product?.id ?: it.id }
            .map { (_, items) ->
                val first = items.first()
                val totalQty = items.sumOf { it.quantity }
                val earliestExpiry = items.mapNotNull { it.expirationDate }.minOrNull()
                val instanceCount = items.size
                first.copy(
                    quantity = totalQty,
                    expirationDate = earliestExpiry,
                    instanceCount = instanceCount
                )
            }
        state.copy(items = grouped)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListState())

    init {
        initializeConfig()
    }

    override fun getDefaultSortConfig(): SortConfig = SortConfig(
        options = listOf(
            SortOption(key = "product__name", labelResId = R.string.sort_name_asc),
            SortOption(key = "-product__name", labelResId = R.string.sort_name_desc),
            SortOption(key = "expiration_date", labelResId = R.string.sort_expiry_asc),
            SortOption(key = "-expiration_date", labelResId = R.string.sort_expiry_desc),
            SortOption(key = "-updated_at", labelResId = R.string.sort_date_desc),
            SortOption(key = "updated_at", labelResId = R.string.sort_date_asc)
        ),
        selectedKey = "-updated_at"
    )

    override fun getDefaultFilterConfig(): FilterConfig = FilterConfig(
        items = listOf(
            FilterItem(
                key = "expiring_soon",
                labelResId = R.string.filter_expiring_soon,
                type = FilterType.TOGGLE,
                value = false
            )
        )
    )

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<InventoryItem>> {
        return api.getAllPaginated(
            page = page,
            ordering = ordering,
            filters = filters.filterValues { it != null && it != false },
            search = search
        )
    }
}
