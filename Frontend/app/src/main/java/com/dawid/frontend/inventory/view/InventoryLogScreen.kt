package com.dawid.frontend.inventory.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.PaginatedListContent
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventory.controller.InventoryLogViewModel

@Composable
fun InventoryLogScreen(
    viewModel: InventoryLogViewModel,
    navController: NavController,
) {
    val listState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (listState.needsRefresh) {
            viewModel.loadItems()
        }
    }

    BaseScreen(
        navController = navController,
        topTitle = stringResource(R.string.inventory_history),
        primaryScreenName = "",
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.inventory_history)
            )
        },
        bottomBar = {},
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                PaginatedListContent(
                    state = listState,
                    emptyTitle = stringResource(R.string.inventory_log_empty),
                    emptyDescription = stringResource(R.string.inventory_log_empty_desc),
                    emptyButtonText = "",
                    emptyIcon = Icons.Outlined.History,
                    itemContent = { log ->
                        InventoryLogCard(log = log)
                    },
                    onLoadMore = viewModel::loadMoreItems,
                    onClearError = viewModel::clearError,
                    onRetry = { viewModel.loadItems(forceRefresh = true) },
                    onSortChanged = viewModel::onSortChanged,
                    onFilterChanged = viewModel::onFilterChanged,
                    onClearFilters = viewModel::clearFilters,
                    onSearch = {},
                    onEmptyButtonClick = null,
                    itemKey = { it.id },
                    showSearch = false,
                )
            }
        }
    )
}
