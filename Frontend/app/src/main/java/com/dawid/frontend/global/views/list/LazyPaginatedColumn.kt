package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R
import com.dawid.frontend.global.state.PaginatedUiState
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * A lazy column with built-in pagination support.
 * Automatically loads more items when scrolling near the bottom.
 *
 * @param state The paginated UI state containing items and pagination info
 * @param onLoadMore Callback triggered when more items should be loaded
 * @param itemContent Composable content for each item
 * @param modifier Modifier for the LazyColumn
 * @param contentPadding Padding around the content
 * @param loadMoreThreshold Number of items from end before triggering load more
 * @param emptyContent Composable shown when list is empty
 * @param loadingContent Composable shown during initial loading
 * @param loadingMoreContent Composable shown at bottom while loading more
 * @param errorContent Composable shown when there's an error
 * @param headerContent Optional header content at the top of the list
 * @param key Function to provide stable keys for items
 */
@Composable
fun <T> LazyPaginatedColumn(
    state: PaginatedUiState<T>,
    onLoadMore: () -> Unit,
    itemContent: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    loadMoreThreshold: Int = 3,
    emptyContent: @Composable () -> Unit = { DefaultEmptyContent() },
    loadingContent: @Composable () -> Unit = { DefaultLoadingContent() },
    loadingMoreContent: @Composable () -> Unit = { DefaultLoadingMoreContent() },
    errorContent: @Composable (String) -> Unit = { DefaultErrorContent(it) },
    headerContent: (@Composable () -> Unit)? = null,
    key: ((T) -> Any)? = null
) {
    val listState = rememberLazyListState()

    // Keep latest state reference for derivedStateOf to track
    val currentState by rememberUpdatedState(state)

    // Detect when to load more
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItemsNumber = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = (layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) + 1

            lastVisibleItemIndex > (totalItemsNumber - loadMoreThreshold) &&
                    currentState.hasNextPage &&
                    !currentState.isLoadingMore &&
                    !currentState.isLoading
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    when {
        state.isLoading && state.items.isEmpty() -> {
            loadingContent()
        }
        state.error != null && state.items.isEmpty() -> {
            errorContent(state.error!!)
        }
        state.isEmpty && !state.isLoading -> {
            emptyContent()
        }
        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Optional header
                if (headerContent != null) {
                    item(key = "__header__") {
                        headerContent()
                    }
                }

                // Items (deduplicate by key to prevent crashes on page overlap)
                val displayItems = if (key != null) {
                    state.items.distinctBy(key)
                } else {
                    state.items
                }

                if (key != null) {
                    items(
                        items = displayItems,
                        key = key
                    ) { item ->
                        itemContent(item)
                    }
                } else {
                    items(displayItems) { item ->
                        itemContent(item)
                    }
                }

                // Loading more indicator
                if (state.isLoadingMore) {
                    item(key = "__loading_more__") {
                        loadingMoreContent()
                    }
                }

                // Bottom spacer for nav bar
                item(key = "__bottom_spacer__") {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun DefaultEmptyContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = stringResource(R.string.empty_list),
                color = CustomFrontendTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DefaultLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun DefaultLoadingMoreContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp
        )
    }
}

@Composable
private fun DefaultErrorContent(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = message,
                color = CustomFrontendTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Extension function to check if LazyListState has scrolled near the end.
 */
fun LazyListState.isNearEnd(threshold: Int = 3): Boolean {
    val layoutInfo = this.layoutInfo
    val totalItemsNumber = layoutInfo.totalItemsCount
    val lastVisibleItemIndex = (layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) + 1
    return lastVisibleItemIndex > (totalItemsNumber - threshold)
}
