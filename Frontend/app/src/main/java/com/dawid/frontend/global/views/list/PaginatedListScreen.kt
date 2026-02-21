package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.state.PaginatedUiState
import com.dawid.frontend.global.views.errorMessages.ApiErrorBanner
import com.dawid.frontend.global.views.screen.BaseScreen

/**
 * Base screen for paginated lists with error handling and infinite scroll.
 *
 * @param state The paginated UI state
 * @param screenTitle Title shown in the toolbar
 * @param emptyTitle Title shown when list is empty
 * @param emptyDescription Description shown when list is empty
 * @param emptyButtonText Button text shown when list is empty
 * @param emptyIcon Icon shown when list is empty
 * @param cardCompose Composable for each item card
 * @param detailsScreen Screen to navigate to on item click
 * @param onLoadMore Called when more items should be loaded
 * @param onClearError Called to clear error state
 * @param onRetry Called to retry failed request
 * @param navController Navigation controller
 * @param onAddClick Called when add button is clicked
 * @param onSortClick Called when sort button is clicked
 * @param onFilterClick Called when filter button is clicked
 * @param onSearch Called when search query changes
 * @param itemKey Function to provide stable keys for items
 */
@Composable
inline fun <reified T> PaginatedListScreen(
    state: PaginatedUiState<T>,
    screenTitle: String,
    emptyTitle: String,
    emptyDescription: String,
    emptyButtonText: String,
    emptyIcon: ImageVector,
    noinline cardCompose: @Composable (item: T, modifier: Modifier, onClick: (String) -> Unit) -> Unit,
    detailsScreen: Screen,
    noinline onLoadMore: () -> Unit,
    noinline onClearError: () -> Unit,
    noinline onRetry: (() -> Unit)? = null,
    navController: NavController = rememberNavController(),
    noinline onEmptyButtonClick: (() -> Unit)? = null,
    noinline onAddClick: () -> Unit = {},
    noinline onSortClick: () -> Unit = {},
    noinline onFilterClick: () -> Unit = {},
    noinline onSortChanged: (String) -> Unit = {},
    noinline onFilterChanged: (String, Any?) -> Unit = { key, value -> },
    noinline onClearFilters: () -> Unit = {},
    noinline onSearch: (String) -> Unit = {},
    noinline itemKey: ((T) -> Any)? = null,
    noinline extraTopBarAction: (@Composable () -> Unit)? = null
) {
    BaseScreen(
        primaryScreenName = screenTitle,
        navController = navController,
        topTitle = screenTitle,
        extraTopBarAction = extraTopBarAction,
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                Column(verticalArrangement = Arrangement.Top) {
                    // Error banner at top
                    ApiErrorBanner(
                        error = state.error,
                        onDismiss = onClearError,
                        onRetry = onRetry
                    )

                    // Search bar
                    SearchBarWithFilter(
                        modifier = Modifier,
                        onSearch = onSearch,
                        sortConfig = state.sortConfig,
                        filterConfig = state.filterConfig,
                        // Podpinamy callbacki
                        onSortChanged = onSortChanged,
                        onFilterChanged = onFilterChanged,
                        onClearFilters = onClearFilters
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
                                itemContent = { item ->
                                    cardCompose(item, Modifier) { itemId ->
                                        navController.navigate(detailsScreen.route + "/$itemId")
                                    }
                                },
                                key = itemKey,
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
        },
        onAddClick = onAddClick
    )
}
