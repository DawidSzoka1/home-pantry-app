package com.dawid.frontend.inventoryItem.controller

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InventoryItemViewModel: ViewModel() {
    private val _inventoryItemState = MutableStateFlow(InventoryItemState())
    val inventoryItemState: StateFlow<InventoryItemState> = _inventoryItemState.asStateFlow()

}