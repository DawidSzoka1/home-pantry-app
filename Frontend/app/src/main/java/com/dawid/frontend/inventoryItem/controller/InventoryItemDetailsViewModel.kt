package com.dawid.frontend.inventoryItem.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InventoryItemDetailsViewModel: ViewModel() {
    private val _itemState = MutableStateFlow<InventoryItem?>(null)
    val itemState: StateFlow<InventoryItem?> = _itemState.asStateFlow()
}