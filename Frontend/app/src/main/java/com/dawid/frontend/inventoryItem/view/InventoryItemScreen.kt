package com.dawid.frontend.inventoryItem.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ProductionQuantityLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.PaginatedListScreen
import com.dawid.frontend.global.views.searchBar.SortBar
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel

@Composable
fun InventoryItemScreen(
    inventoryItemViewModel: InventoryItemViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    inventoryItemViewModel.getString = { it -> context.getString(it) }
    val uiState by inventoryItemViewModel.uiState.collectAsState()

    val sortOptions = listOf(
        "Alfabetycznie (A-Z)",
        "Alfabetycznie (Z-A)",
        "Ilość (rosnąco)",
        "Ilość (malejąco)",
        "Data dodania (najnowsze)",
        "Data dodania (najstarsze)"
    )
    var showSortSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (uiState.needsRefresh) {
            inventoryItemViewModel.loadItems()
        }
    }

    PaginatedListScreen(
        state = uiState,
        screenTitle = stringResource(R.string.inventory_item),
        emptyTitle = stringResource(R.string.empty_inventory_title),
        emptyDescription = stringResource(R.string.empty_inventory_description),
        emptyButtonText = stringResource(R.string.empty_inventory_button),
        emptyIcon = Icons.Outlined.ProductionQuantityLimits,
        cardCompose = { inventoryItem, modifier, onClick ->
            InventoryItemCard(inventoryItem, modifier, onClick)
        },
        detailsScreen = Screen.InventoryItemDetails,
        onLoadMore = { inventoryItemViewModel.loadMoreItems() },
        onClearError = { inventoryItemViewModel.clearError() },
        onRetry = { inventoryItemViewModel.loadItems(forceRefresh = true) },
        navController = navController,
        onEmptyButtonClick = { navController.navigate(Screen.InventoryItemAdd.route) },
        onAddClick = { navController.navigate(route = Screen.InventoryItemAdd.route) },
        onSortClick = { showSortSheet = true },
        itemKey = { inventoryItem: InventoryItem -> inventoryItem.id.toString() }
    )

//    if (showSortSheet) {
//        SortBar(
//            options = sortOptions,
//            selectedOption = uiState.sortBy,
//            onOptionSelected = { selected ->
//                inventoryItemViewModel.onSortChanged(selected)
//            },
//            onDismiss = { showSortSheet = false }
//        )
//    }
}
