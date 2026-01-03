package com.dawid.frontend.inventoryItem.add.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InventoryItemAddViewModel : ViewModel() {
    private val _inventoryItemAddState = MutableStateFlow(InventoryItemAddState())
    val inventoryItemAddState: StateFlow<InventoryItemAddState> =
        _inventoryItemAddState.asStateFlow()

    fun updateState(update: InventoryItemAddState.() -> InventoryItemAddState) {
        _inventoryItemAddState.value = _inventoryItemAddState.value.update()
    }

    /**
     * Pre-fill data from scanned barcode.
     */
    fun prefillFromBarcode(barcode: String?, name: String?, productId: Int?) {
        if (barcode.isNullOrEmpty()) return
        _inventoryItemAddState.value = _inventoryItemAddState.value.copy(
            barcode = barcode,
            name = name ?: "",
            productId = productId
        )
    }
}