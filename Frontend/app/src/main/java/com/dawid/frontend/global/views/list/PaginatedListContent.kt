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

/**
 * Reusable paginated list content with search, sort, and filter.
 * Use this inside any screen that needs a paginated list.
 *
 * @param state The paginated UI state
 * @param emptyTitle Title shown when list is empty
 * @param emptyDescription Description shown when list is empty
 * @param emptyButtonText Button text shown when list is empty
 * @param emptyIcon Icon shown when list is empty
 * @param itemContent Composable for each item
 * @param onLoadMore Called when more items should be loaded
 * @param onClearError Called to clear error state
 * @param onRetry Called to retry failed request
 * @param onSortChanged Called when sort option is selected
 * @param onFilterChanged Called when filter value changes
 * @param onClearFilters Called when filters are cleared
 * @param onSearch Called when search query changes
 * @param onEmptyButtonClick Called when empty state button is clicked
 * @param itemKey Function to provide stable keys for items
 * @param showSearch Whether to show search field
 * @param showSort Whether to show sort button
 * @param showFilter Whether to show filter button
 * @param headerContent Optional header content above the list
 * @param modifier Modifier for the content
 */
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
        // Error banner at top
        ApiErrorBanner(
            error = state.error,
            onDismiss = onClearError,
            onRetry = onRetry
        )
//        headerContent?.invoke()
        // Search bar with sort/filter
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

        // Content: Empty, Loading, or List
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

/**
 * Simplified version without search/sort/filter UI.
 * Just shows the paginated list with header support.
 */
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
        // Error banner
        ApiErrorBanner(
            error = state.error,
            onDismiss = onClearError,
            onRetry = onRetry
        )

        // List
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
