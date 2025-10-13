package com.dawid.frLoginResponseontend.presentation.inventory

import com.dawid.frontend.api.responseModel.Inventory

data class InventoryState(
    val data: List<Inventory> = emptyList(),
    val loaded: Boolean = false
)
