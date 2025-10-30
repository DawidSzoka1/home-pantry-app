package com.dawid.frontend.inventoryItem.controller

data class InventoryItemState(
    val data: List<InventoryItem> = emptyList(),
    val isEmpty: Boolean = true
)
