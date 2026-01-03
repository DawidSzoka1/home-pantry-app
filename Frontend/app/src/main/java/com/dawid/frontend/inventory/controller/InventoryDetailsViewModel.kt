package com.dawid.frontend.inventory.controller

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.FilterItem
import com.dawid.frontend.global.views.list.FilterType
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response

/**
 * State for inventory header (non-paginated data).
 */
data class InventoryHeaderState(
    val inventory: Inventory? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * ViewModel for inventory details screen.
 * Combines inventory header data with paginated inventory items list.
 */
class InventoryDetailsViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : BasePaginatedViewModel<InventoryItem>(application) {

    private val inventoryId: Int = checkNotNull(savedStateHandle.get<String>("inventoryId")).toInt()

    private val _headerState = MutableStateFlow(InventoryHeaderState())
    val headerState = _headerState.asStateFlow()

    private val inventoryService = ApiProvider.create<InventoryService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()

    override val pageSize: Int = RequestConstants.PAGE_SIZE

    init {
        initializeConfig()
        loadInventoryHeader()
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
        search: String?
    ): Response<PaginatedResponse<InventoryItem>> {
        return inventoryItemService.getAllPaginated(
            page = page,
            pageSize = pageSize,
            inventoryId = inventoryId,
            ordering = ordering,
            search = search,
            filters = filters.filterValues { it != null && it != false }
        )
    }

    /**
     * Load inventory header data (name, icon, description).
     */
    private fun loadInventoryHeader() {
        viewModelScope.launch {
            _headerState.update { it.copy(isLoading = true, error = null) }

            handleApiResponse(
                call = { inventoryService.getInventory(inventoryId) },
                onSuccess = { inventory ->
                    _headerState.update {
                        it.copy(
                            inventory = inventory,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                getString = { getString(it) },
                onError = { errorMessage ->
                    _headerState.update {
                        it.copy(isLoading = false, error = errorMessage)
                    }
                }
            )
        }
    }

    /**
     * Refresh both header and items list.
     */
    fun refreshAll() {
        loadInventoryHeader()
        loadItems(forceRefresh = true)
    }
}
