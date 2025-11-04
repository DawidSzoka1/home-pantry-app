package com.dawid.frontend.inventory.controller

import com.dawid.frontend.inventory.responseModel.Inventory

data class InventoryState(
    val data: List<Inventory> = emptyList(),
    val isEmpty: Boolean = true,
    val needRefresh: Boolean = true
)