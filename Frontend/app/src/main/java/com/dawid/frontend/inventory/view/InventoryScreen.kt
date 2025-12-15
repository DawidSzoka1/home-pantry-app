package com.dawid.frontend.inventory.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.inventory.controller.InventoryViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    inventoryViewModel.getString = { it -> context.getString(it) }
    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
    val refreshResult by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("refresh_inventory", inventoryState.needRefresh)!!.collectAsState()



    LaunchedEffect(refreshResult) {
        if (refreshResult) {
            inventoryViewModel.refresh()
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<Boolean>("refresh_inventory")
        }
    }


    BaseListScreen(
        data = inventoryState.data,
        screenTitle = stringResource(R.string.inventory),
        title = stringResource(R.string.empty_inventory_title),
        description = stringResource(R.string.empty_inventory_description),
        buttonText = stringResource(R.string.empty_inventory_button),
        icon = Icons.Outlined.Inventory2,
        cardCompose = { inventory, modifier, onClick ->
            InventoryCard(inventory, modifier, onClick)
        },
        onEmptyButtonClick = {},
        isEmpty = inventoryState.data.isEmpty(),
        navController = navController,
        detailsScreen = Screen.InventoryDetails,
        onAddClick = { navController.navigate(Screen.InventoryAdd.route) }
    )
}