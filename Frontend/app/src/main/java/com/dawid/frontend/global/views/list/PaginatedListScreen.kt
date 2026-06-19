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
                    ApiErrorBanner(
                        error = state.error,
                        onDismiss = onClearError,
                        onRetry = onRetry
                    )

                    SearchBarWithFilter(
                        modifier = Modifier,
                        onSearch = onSearch,
                        sortConfig = state.sortConfig,
                        filterConfig = state.filterConfig,
                        onSortChanged = onSortChanged,
                        onFilterChanged = onFilterChanged,
                        onClearFilters = onClearFilters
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
