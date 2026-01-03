package com.dawid.frontend.inventory.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.PaginatedListScreen
import com.dawid.frontend.global.views.searchBar.SortBar
import com.dawid.frontend.inventory.controller.InventoryViewModel
import com.dawid.frontend.inventory.responseModel.Inventory

@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    inventoryViewModel.getString = { it -> context.getString(it) }
    val uiState by inventoryViewModel.uiState.collectAsState()

    val sortOptions = listOf(
        "Alfabetycznie (A-Z)",
        "Alfabetycznie (Z-A)",
        "Data utworzenia (najnowsze)",
        "Data utworzenia (najstarsze)"
    )
    var showSortSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (uiState.needsRefresh) {
            inventoryViewModel.loadItems()
        }
    }

    PaginatedListScreen(
        state = uiState,
        screenTitle = stringResource(R.string.inventory),
        emptyTitle = stringResource(R.string.empty_inventory_title),
        emptyDescription = stringResource(R.string.empty_inventory_description),
        emptyButtonText = stringResource(R.string.empty_inventory_button),
        emptyIcon = Icons.Outlined.Inventory2,
        cardCompose = { inventory, modifier, onClick ->
            InventoryCard(inventory, modifier, onClick)
        },
        detailsScreen = Screen.InventoryDetails,
        onLoadMore = { inventoryViewModel.loadMoreItems() },
        onClearError = { inventoryViewModel.clearError() },
        onRetry = { inventoryViewModel.loadItems(forceRefresh = true) },
        navController = navController,
        onEmptyButtonClick = { navController.navigate(Screen.InventoryAdd.route) },
        onAddClick = { navController.navigate(Screen.InventoryAdd.route) },
        onSortClick = { showSortSheet = true },
        onSearch = { query -> inventoryViewModel.onSearchChanged(query) },
        onSortChanged = { sortKey -> inventoryViewModel.onSortChanged(sortKey) },
        onFilterChanged = { key, value -> inventoryViewModel.onFilterChanged(key, value) },
        onClearFilters = { inventoryViewModel.clearFilters() },
        itemKey = { inventory: Inventory -> inventory.id!! }
    )

}
