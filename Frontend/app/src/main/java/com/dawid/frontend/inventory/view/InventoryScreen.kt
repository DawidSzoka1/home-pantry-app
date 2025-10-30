package com.dawid.frontend.inventory.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.inventory.controller.InventoryViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    navController: NavController = rememberNavController()
) {
    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
//    LaunchedEffect(Unit) {
//        inventoryViewModel.loadData()
//    }
    BaseListScreen(
        data = inventoryState.data,
        screenTitle = stringResource(R.string.inventory),
        title = "Brak magazynów",
        description = "Zacznij od dodania swojego pierwszego magazynu, aby organizować produkty.",
        buttonText = "Dodaj pierwszy magazyn",
        icon = Icons.Outlined.Inventory2,
        cardCompose = { inventory, modifier, onClick ->
             InventoryCard(inventory, modifier)
                      },
        onEmptyButtonClick = {},
        isEmpty = inventoryState.isEmpty,
        navController = navController
    )
}