package com.dawid.frontend.inventory.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.global.views.list.PaginatedListContent
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.inventory.controller.InventoryDetailsViewModel
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventoryItem.view.InventoryItemCard
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun InventoryDetailsScreen(
    navController: NavController,
    viewModel: InventoryDetailsViewModel = viewModel()
) {
    val headerState by viewModel.headerState.collectAsState()
    val listState by viewModel.uiState.collectAsState()

    // Initialize getString for ViewModel
    LaunchedEffect(Unit) {
        viewModel.loadItems()
    }

    BaseScreen(
        navController = navController,
        topTitle = headerState.inventory?.name ?: stringResource(R.string.inventory_items_title),
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                when {
                    headerState.isLoading && listState.isLoading -> {
                        // Both loading
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                    headerState.error != null -> {
                        // Header error
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = headerState.error ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { viewModel.refreshAll() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    else -> {
                        // Content with header and paginated list
                        PaginatedListContent(
                            state = listState,
                            emptyTitle = stringResource(R.string.inventory_items_empty),
                            emptyDescription = stringResource(R.string.inventory_empty_description),
                            emptyButtonText = stringResource(R.string.add_product),
                            emptyIcon = Icons.Default.Inventory2,
                            itemContent = { item ->
                                InventoryItemCard(
                                    inventoryItem = item,
                                    modifier = Modifier,
                                    onClick = { itemId ->
                                        navController.navigate(Screen.InventoryItemDetails.route + "/$itemId")
                                    }
                                )
                            },
                            onLoadMore = viewModel::loadMoreItems,
                            onClearError = viewModel::clearError,
                            onRetry = { viewModel.loadItems(forceRefresh = true) },
                            onSortChanged = viewModel::onSortChanged,
                            onFilterChanged = viewModel::onFilterChanged,
                            onClearFilters = viewModel::clearFilters,
                            onSearch = viewModel::onSearchChanged,
                            onEmptyButtonClick = {
                                navController.navigate(
                                    Screen.InventoryItemAdd.route + "/${headerState.inventory?.id}"
                                )
                            },
                            itemKey = { it.id ?: 0 },
                            headerContent = {
                                InventoryHeader(
                                    inventory = headerState.inventory,
                                    itemCount = listState.totalItems
                                )
                            }
                        )
                    }
                }
            }
        },
        onAddClick = {
            headerState.inventory?.id?.let { id ->
                navController.navigate(Screen.InventoryItemAdd.route + "/$id")
            }
        }
    )
}

@Composable
private fun InventoryHeader(
    inventory: Inventory?,
    itemCount: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        // Icon
        val iconVector: ImageVector = inventory?.iconName?.let {
            IconMapper.getIconByName(it)
        } ?: IconMapper.getIconByName("home")

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Name
        Text(
            text = inventory?.name ?: stringResource(R.string.no_name),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText,
            textAlign = TextAlign.Center
        )

        // Description
        if (!inventory?.description.isNullOrBlank()) {
            Text(
                text = inventory.description,
                fontSize = 14.sp,
                color = CustomFrontendTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }

        // Item count
        Text(
            text = if (itemCount == 1)
                stringResource(R.string.product_count, itemCount)
            else
                stringResource(R.string.products_count, itemCount),
            fontSize = 14.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(8.dp))
    }
}
