package com.dawid.frontend.inventoryItem.controller

data class InventoryItemState(
    val data: List<InventoryItem> = listOf(),
    val isEmpty: Boolean = true
)
