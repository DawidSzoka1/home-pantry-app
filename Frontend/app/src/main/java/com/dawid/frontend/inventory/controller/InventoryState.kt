package com.dawid.frontend.inventory.controller

import com.dawid.frontend.inventory.responseModel.Inventory

data class InventoryState(
    val data: List<Inventory> = emptyList(),
    val loaded: Boolean = false,
    val isEmpty: Boolean = true
)