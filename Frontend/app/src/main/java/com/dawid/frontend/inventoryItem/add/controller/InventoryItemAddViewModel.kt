package com.dawid.frontend.inventoryItem.add.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.inventoryItem.controller.InventoryItemCreateRequest
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import com.dawid.frontend.scanner.service.ProductService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InventoryItemAddViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(InventoryItemAddState())
    val inventoryItemAddState: StateFlow<InventoryItemAddState> = _state.asStateFlow()

    lateinit var getString: ((Int) -> String)

    private val inventoryService = ApiProvider.create<InventoryService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()
    private val productService = ApiProvider.create<ProductService>()

    fun updateState(update: InventoryItemAddState.() -> InventoryItemAddState) {
        _state.value = _state.value.update()
    }

    fun prefillFromBarcode(barcode: String?, name: String?, productId: Int?) {
        if (barcode.isNullOrEmpty()) return
        _state.update {
            it.copy(
                barcode = barcode,
                name = name ?: "",
                productId = productId
            )
        }
    }

    fun preselectInventory(inventoryId: Int) {
        _state.update { it.copy(selectedInventoryId = inventoryId) }
    }

    fun lookupBarcode() {
        val barcode = _state.value.barcode
        if (barcode.isBlank()) return

        _state.update { it.copy(isLookingUp = true, error = null) }

        viewModelScope.launch {
            handleApiResponse(
                call = { productService.findByBarcode(barcode) },
                onSuccess = { response ->
                    val product = response.product
                    if (product != null) {
                        _state.update {
                            it.copy(
                                isLookingUp = false,
                                productId = product.id,
                                name = product.displayName,
                                brand = product.brand ?: "",
                                error = null
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isLookingUp = false,
                                error = getString(R.string.barcode_not_found)
                            )
                        }
                    }
                },
                getString = getString,
                onError = { message ->
                    _state.update { it.copy(isLookingUp = false, error = message) }
                }
            )
        }
    }

    fun loadInventories() {
        viewModelScope.launch {
            handleApiResponse(
                call = { inventoryService.getAllPaginated(pageSize = 100, filters = emptyMap()) },
                onSuccess = { response ->
                    val inventories = response.results
                    _state.update {
                        it.copy(
                            inventories = inventories,
                            selectedInventoryId = if (it.selectedInventoryId == null && inventories.isNotEmpty())
                                inventories.first().id else it.selectedInventoryId
                        )
                    }
                },
                getString = getString,
                onError = { }
            )
        }
    }

    fun saveItem(onSuccess: () -> Unit) {
        val state = _state.value
        val errors = mutableMapOf<String, String>()

        if (state.name.isBlank()) {
            errors["name"] = getString(R.string.product_name_required)
        }
        if (state.quantity.isBlank() || state.quantity.toDoubleOrNull() == null || state.quantity.toDouble() <= 0) {
            errors["quantity"] = getString(R.string.quantity_required)
        }
        if (state.selectedInventoryId == null) {
            errors["inventory"] = getString(R.string.inventory_required)
        }

        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, error = errors.values.first()) }
            return
        }

        _state.update { it.copy(isLoading = true, error = null, fieldErrors = emptyMap()) }

        viewModelScope.launch {
            if (state.productId != null) {
                createInventoryItemOnly(state, onSuccess)
            } else {
                createProductWithItem(state, onSuccess)
            }
        }
    }

    /**
     * Product already exists (from scanner) - just create the inventory item.
     */
    private suspend fun createInventoryItemOnly(state: InventoryItemAddState, onSuccess: () -> Unit) {
        val expirationDate = formatExpirationDate(state.expiryDateMillis)

        val request = InventoryItemCreateRequest(
            productId = state.productId!!,
            inventory = state.selectedInventoryId!!,
            quantity = state.quantity.toDouble(),
            unitOfMeasure = state.unit,
            expirationDate = expirationDate
        )

        handleApiResponse(
            call = { inventoryItemService.createInventoryItem(request) },
            onSuccess = {
                _state.update { it.copy(isLoading = false, isSuccess = true) }
                onSuccess()
            },
            getString = getString,
            onError = { message ->
                _state.update { it.copy(isLoading = false, error = message) }
            }
        )
    }

    /**
     * Product doesn't exist - use create-with-item endpoint to create
     * Product + Nutriments + InventoryItem in one atomic call.
     */
    private suspend fun createProductWithItem(state: InventoryItemAddState, onSuccess: () -> Unit) {
        val expirationDate = formatExpirationDate(state.expiryDateMillis)

        val body = buildMap<String, Any?> {
            put("product", buildMap {
                put("name", state.name)
                put("brand", state.brand.ifBlank { "" })
                put("barcode", state.barcode.ifBlank { "" })
            })
            put("nutriments", buildMap {
                put("calories", state.calories.toDoubleOrNull() ?: 0.0)
                put("protein", state.protein.toDoubleOrNull() ?: 0.0)
                put("fat", state.fats.toDoubleOrNull() ?: 0.0)
                put("carbohydrates", state.carbs.toDoubleOrNull() ?: 0.0)
            })
            put("inventory_item", buildMap {
                put("inventory", state.selectedInventoryId)
                put("quantity", state.quantity.toDouble())
                put("unit_of_measure", state.unit)
                if (expirationDate != null) put("expiration_date", expirationDate)
            })
        }

        handleApiResponse(
            call = { productService.createProductWithItem(body) },
            onSuccess = {
                _state.update { it.copy(isLoading = false, isSuccess = true) }
                onSuccess()
            },
            getString = getString,
            onError = { message ->
                _state.update { it.copy(isLoading = false, error = message) }
            }
        )
    }

    private fun formatExpirationDate(millis: Long?): String? {
        return millis?.let {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it))
        }
    }
}
