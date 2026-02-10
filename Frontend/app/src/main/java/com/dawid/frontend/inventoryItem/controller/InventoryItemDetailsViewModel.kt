package com.dawid.frontend.inventoryItem.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import com.dawid.frontend.scanner.service.ProductService
import com.dawid.frontend.scanner.service.UserProductResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State for the inventory item details screen.
 */
data class InventoryItemDetailsState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val product: ProductDto? = null,
    val instances: List<InventoryItem> = emptyList(),
    val inventoryMap: Map<Int, Inventory> = emptyMap(),
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false
) {
    /**
     * Instances grouped by inventory ID for display.
     */
    val groupedByWarehouse: Map<Int?, List<InventoryItem>>
        get() = instances.groupBy { it.inventory }

    /**
     * Get inventory name by ID from the cached map.
     */
    fun getInventoryName(inventoryId: Int?): String {
        if (inventoryId == null) return "—"
        return inventoryMap[inventoryId]?.name ?: "Magazyn #$inventoryId"
    }

    /**
     * Get inventory icon name by ID.
     */
    fun getInventoryIcon(inventoryId: Int?): String {
        if (inventoryId == null) return "home"
        return inventoryMap[inventoryId]?.iconName ?: "home"
    }
}

/**
 * ViewModel for the product details screen.
 * Loads product data, inventory instances, and inventory names.
 */
class InventoryItemDetailsViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(InventoryItemDetailsState())
    val state: StateFlow<InventoryItemDetailsState> = _state.asStateFlow()

    private val productService = ApiProvider.create<ProductService>()
    private val inventoryService = ApiProvider.create<InventoryService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()

    /**
     * Load product details and all user instances from GET /products/{id}/user-product/.
     * Also loads inventory names for grouping.
     */
    fun loadProductDetails(productId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            handleApiResponse(
                call = { productService.getUserProduct(productId) },
                onSuccess = { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            product = response.product,
                            instances = response.instances
                        )
                    }
                    loadInventoryNames(response)
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoading = false, error = error) }
                }
            )
        }
    }

    /**
     * Load inventory names for all unique inventory IDs in instances.
     */
    private fun loadInventoryNames(response: UserProductResponse) {
        val inventoryIds = response.instances
            .mapNotNull { it.inventory }
            .distinct()

        if (inventoryIds.isEmpty()) return

        viewModelScope.launch {
            val inventoryMap = mutableMapOf<Int, Inventory>()
            for (id in inventoryIds) {
                handleApiResponse(
                    call = { inventoryService.getInventory(id) },
                    onSuccess = { inventory ->
                        inventoryMap[id] = inventory
                    },
                    getString = getString,
                    onError = { }
                )
            }
            _state.update { it.copy(inventoryMap = inventoryMap) }
        }
    }

    fun deleteInstance(instanceId: Int, productId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true) }
            handleApiResponse(
                call = { inventoryItemService.deleteInventoryItem(instanceId) },
                onSuccess = {
                    _state.update { it.copy(isDeleting = false, deleteSuccess = true) }
                    loadProductDetails(productId)
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isDeleting = false, error = error) }
                }
            )
        }
    }

    fun clearDeleteSuccess() {
        _state.update { it.copy(deleteSuccess = false) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
