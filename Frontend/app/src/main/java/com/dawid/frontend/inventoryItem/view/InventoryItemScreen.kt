package com.dawid.frontend.inventoryItem.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ProductionQuantityLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel

@Composable
fun InventoryItemScreen(
    inventoryItemViewModel: InventoryItemViewModel,
    navController: NavController = rememberNavController()
) {
    val inventoryItemState by inventoryItemViewModel.inventoryItemState.collectAsState()
    BaseListScreen(
        data = inventoryItemState.data,
        screenTitle = stringResource(R.string.inventory_item),
        title = "Brak produktow",
        description = "Zacznij od dodania swojego pierwszego produktu.",
        buttonText = "Dodaj pierwszy produkt",
        icon = Icons.Outlined.ProductionQuantityLimits,
        cardCompose = { inventoryItem, modifier, onClick ->
            InventoryItemCard(inventoryItem, modifier, onClick)
        },
        onEmptyButtonClick = {},
        isEmpty = false,
        navController = navController,
        onAddClick = { navController.navigate(Screen.InventoryItemAdd.route) },
        detailsScreen = Screen.InventoryItemDetails
    )
}
