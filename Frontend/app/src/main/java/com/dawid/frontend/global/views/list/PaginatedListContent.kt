package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dawid.frontend.global.state.PaginatedUiState
import com.dawid.frontend.global.views.errorMessages.ApiErrorBanner

@Composable
fun <T> PaginatedListContent(
    state: PaginatedUiState<T>,
    emptyTitle: String,
    emptyDescription: String,
    emptyButtonText: String,
    emptyIcon: ImageVector,
    itemContent: @Composable (T) -> Unit,
    onLoadMore: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onSortChanged: (String) -> Unit = {},
    onFilterChanged: (String, Any?) -> Unit = { _, _ -> },
    onClearFilters: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    onEmptyButtonClick: (() -> Unit)? = null,
    itemKey: ((T) -> Any)? = null,
    showSearch: Boolean = true,
    showSort: Boolean = true,
    showFilter: Boolean = true,
    headerContent: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        ApiErrorBanner(
            error = state.error,
            onDismiss = onClearError,
            onRetry = onRetry
        )
        SearchBarWithFilter(
            modifier = Modifier,
            sortConfig = state.sortConfig,
            filterConfig = state.filterConfig,
            onSortChanged = onSortChanged,
            onFilterChanged = onFilterChanged,
            onClearFilters = onClearFilters,
            onSearch = onSearch,
            showSearch = showSearch,
            showSort = showSort && state.sortConfig.options.isNotEmpty(),
            showFilter = showFilter && state.filterConfig.items.isNotEmpty()
        )

        when {
            state.isEmpty && !state.isLoading && state.error == null -> {
                EmptyList(
                    modifier = Modifier,
                    title = emptyTitle,
                    description = emptyDescription,
                    buttonText = emptyButtonText,
                    icon = emptyIcon,
                    onButtonClick = onEmptyButtonClick
                )
            }
            else -> {
                LazyPaginatedColumn(
                    state = state,
                    onLoadMore = onLoadMore,
                    itemContent = itemContent,
                    key = itemKey,
                    headerContent = headerContent,
                    contentPadding = contentPadding,
                    emptyContent = {
                        EmptyList(
                            modifier = Modifier,
                            title = emptyTitle,
                            description = emptyDescription,
                            buttonText = emptyButtonText,
                            icon = emptyIcon,
                            onButtonClick = onEmptyButtonClick
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun <T> SimplePaginatedListContent(
    state: PaginatedUiState<T>,
    emptyTitle: String,
    emptyDescription: String,
    emptyIcon: ImageVector,
    itemContent: @Composable (T) -> Unit,
    onLoadMore: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onEmptyButtonClick: (() -> Unit)? = null,
    emptyButtonText: String = "",
    itemKey: ((T) -> Any)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        ApiErrorBanner(
            error = state.error,
            onDismiss = onClearError,
            onRetry = onRetry
        )

        LazyPaginatedColumn(
            state = state,
            onLoadMore = onLoadMore,
            itemContent = itemContent,
            key = itemKey,
            headerContent = headerContent,
            contentPadding = contentPadding,
            emptyContent = {
                EmptyList(
                    modifier = Modifier,
                    title = emptyTitle,
                    description = emptyDescription,
                    buttonText = emptyButtonText,
                    icon = emptyIcon,
                    onButtonClick = onEmptyButtonClick
                )
            }
        )
    }
}
