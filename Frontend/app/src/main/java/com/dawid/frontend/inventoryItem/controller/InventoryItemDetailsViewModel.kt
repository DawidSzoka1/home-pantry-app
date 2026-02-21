package com.dawid.frontend.inventoryItem.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import com.dawid.frontend.macro.DailyLogRequest
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.service.MacroService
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
    val deleteSuccessNoInstances: Boolean = false,

    // Use product sheet
    val showUseProductSheet: Boolean = false,
    val useProductAmount: String = "100",
    val useProductUnit: String = "g",
    val useProductAvailableUnits: Map<String, Double> = emptyMap(),
    val useProductMealType: MealType = MealType.SNACK,
    val useProductSelectedInstanceId: Int? = null,
    val useProductPreviewCalories: Double = 0.0,
    val useProductPreviewProtein: Double = 0.0,
    val useProductPreviewFat: Double = 0.0,
    val useProductPreviewCarbs: Double = 0.0,
    val isUseProductSubmitting: Boolean = false,
    val useProductSuccess: Boolean = false
) {
    val groupedByWarehouse: Map<Int?, List<InventoryItem>>
        get() = instances.groupBy { it.inventory }

    fun getInventoryName(inventoryId: Int?): String {
        if (inventoryId == null) return "—"
        return inventoryMap[inventoryId]?.name ?: "Magazyn #$inventoryId"
    }

    fun getInventoryIcon(inventoryId: Int?): String {
        if (inventoryId == null) return "home"
        return inventoryMap[inventoryId]?.iconName ?: "home"
    }
}

class InventoryItemDetailsViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(InventoryItemDetailsState())
    val state: StateFlow<InventoryItemDetailsState> = _state.asStateFlow()

    private val productService = ApiProvider.create<ProductService>()
    private val inventoryService = ApiProvider.create<InventoryService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()
    private val macroService = ApiProvider.create<MacroService>()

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

    // --- Delete ---

    var onDataChanged: (() -> Unit)? = null

    fun deleteInstance(instanceId: Int, productId: Int, successMessage: String) {
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true) }
            handleApiResponse(
                call = { inventoryItemService.deleteInventoryItem(instanceId) },
                onSuccess = {
                    // Optimistically remove deleted instance from local state
                    val remaining = _state.value.instances.filter { it.id != instanceId }
                    if (remaining.isEmpty()) {
                        _state.update {
                            it.copy(isDeleting = false, deleteSuccessNoInstances = true)
                        }
                        SnackbarManager.showMessage(successMessage)
                    } else {
                        _state.update {
                            it.copy(isDeleting = false, instances = remaining)
                        }
                        SnackbarManager.showMessage(successMessage)
                    }
                    onDataChanged?.invoke()
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isDeleting = false, error = error) }
                }
            )
        }
    }

    fun clearDeleteSuccessNoInstances() {
        _state.update { it.copy(deleteSuccessNoInstances = false) }
    }

    // --- Use Product ---

    fun showUseProduct() {
        val product = _state.value.product ?: return
        val nut = product.nutriments

        val units = buildMap {
            put("g", 1.0)
            product.conversions?.forEach { (name, gramsPerUnit) ->
                put(unitNameToAbbreviation(name), gramsPerUnit)
            }
        }

        // Pre-select instance with shortest expiry (FEFO)
        val instances = _state.value.instances
        val defaultInstance = instances
            .filter { !it.expirationDate.isNullOrBlank() }
            .minByOrNull { it.expirationDate!! }
            ?: instances.firstOrNull()

        _state.update {
            it.copy(
                showUseProductSheet = true,
                useProductAmount = "100",
                useProductUnit = "g",
                useProductAvailableUnits = units,
                useProductMealType = MealType.SNACK,
                useProductSelectedInstanceId = defaultInstance?.id,
                useProductPreviewCalories = nut?.calories ?: 0.0,
                useProductPreviewProtein = nut?.protein ?: 0.0,
                useProductPreviewFat = nut?.fat ?: 0.0,
                useProductPreviewCarbs = nut?.carbohydrates ?: 0.0,
                isUseProductSubmitting = false,
                useProductSuccess = false
            )
        }
    }

    fun dismissUseProduct() {
        _state.update {
            it.copy(
                showUseProductSheet = false,
                useProductAmount = "100",
                useProductUnit = "g",
                useProductAvailableUnits = emptyMap(),
                useProductSelectedInstanceId = null,
                useProductPreviewCalories = 0.0,
                useProductPreviewProtein = 0.0,
                useProductPreviewFat = 0.0,
                useProductPreviewCarbs = 0.0,
                isUseProductSubmitting = false,
                useProductSuccess = false
            )
        }
    }

    fun updateUseProductAmount(amount: String) {
        _state.update { it.copy(useProductAmount = amount) }
        recalculateUseProductPreview()
    }

    fun selectUseProductUnit(unit: String) {
        _state.update { it.copy(useProductUnit = unit) }
        recalculateUseProductPreview()
    }

    fun updateUseProductMealType(mealType: MealType) {
        _state.update { it.copy(useProductMealType = mealType) }
    }

    fun selectUseProductInstance(instanceId: Int?) {
        _state.update { it.copy(useProductSelectedInstanceId = instanceId) }
    }

    private fun recalculateUseProductPreview() {
        val s = _state.value
        val amountVal = s.useProductAmount.toDoubleOrNull() ?: return
        val nut = s.product?.nutriments ?: return
        val gramsPerUnit = s.useProductAvailableUnits[s.useProductUnit] ?: 1.0
        val factor = (amountVal * gramsPerUnit) / 100.0

        _state.update {
            it.copy(
                useProductPreviewCalories = (nut.calories ?: 0.0) * factor,
                useProductPreviewProtein = (nut.protein ?: 0.0) * factor,
                useProductPreviewFat = (nut.fat ?: 0.0) * factor,
                useProductPreviewCarbs = (nut.carbohydrates ?: 0.0) * factor
            )
        }
    }

    fun submitUseProduct(successMessage: String) {
        val s = _state.value
        val product = s.product ?: return
        val amountVal = s.useProductAmount.toDoubleOrNull() ?: return
        val gramsPerUnit = s.useProductAvailableUnits[s.useProductUnit] ?: 1.0
        val amountInGrams = amountVal * gramsPerUnit

        viewModelScope.launch {
            _state.update { it.copy(isUseProductSubmitting = true) }
            handleApiResponse(
                call = {
                    macroService.createDailyLog(
                        DailyLogRequest(
                            product = product.id,
                            amountConsumed = amountInGrams,
                            mealType = s.useProductMealType.value,
                            inventoryItemId = s.useProductSelectedInstanceId
                        )
                    )
                },
                onSuccess = {
                    _state.update { it.copy(isUseProductSubmitting = false, useProductSuccess = true) }
                    SnackbarManager.showMessage(successMessage)
                    onDataChanged?.invoke()
                    // Reload product details to reflect inventory changes
                    loadProductDetails(product.id)
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isUseProductSubmitting = false, error = error) }
                }
            )
        }
    }

    private fun unitNameToAbbreviation(name: String): String = when (name.lowercase()) {
        "kilogram" -> "kg"
        "sztuka" -> "szt"
        "mililitr" -> "ml"
        "litr" -> "l"
        "opakowanie" -> "op"
        "łyżka" -> "łyżka"
        "łyżeczka" -> "łyżeczka"
        "szklanka" -> "szkl"
        "plaster" -> "plaster"
        else -> name.lowercase()
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
