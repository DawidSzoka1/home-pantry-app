package com.dawid.frontend.macro.daily.addMeal.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ProductionQuantityLimits
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R
import com.dawid.frontend.global.state.ListState
import com.dawid.frontend.global.views.list.LazyPaginatedColumn
import com.dawid.frontend.global.views.list.SearchBarWithFilter
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel
import com.dawid.frontend.inventoryItem.controller.ProductDto
import com.dawid.frontend.inventoryItem.view.InventoryItemCard
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun ProductSelectionTab(
    inventoryItemViewModel: InventoryItemViewModel,
    state: ListState<InventoryItem>,
    onProductSelected: (ProductDto) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SearchBarWithFilter(
            sortConfig = state.sortConfig,
            filterConfig = state.filterConfig,
            onSearch = { query -> inventoryItemViewModel.onSearchChanged(query) },
            onSortChanged = { sortKey -> inventoryItemViewModel.onSortChanged(sortKey) },
            onFilterChanged = { key, value -> inventoryItemViewModel.onFilterChanged(key, value) },
            onClearFilters = { inventoryItemViewModel.clearFilters() }
        )

        LazyPaginatedColumn(
            state = state,
            onLoadMore = { inventoryItemViewModel.loadMoreItems() },
            itemContent = { item ->
                InventoryItemCard(
                    inventoryItem = item,
                    onClick = {
                        item.product?.let { product -> onProductSelected(product) }
                    }
                )
            },
            key = { item -> (item.product?.id ?: item.id ?: 0) },
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.ProductionQuantityLimits,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.textSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.no_products_found),
                            color = CustomFrontendTheme.colors.textSecondary
                        )
                    }
                }
            }
        )
    }
}
