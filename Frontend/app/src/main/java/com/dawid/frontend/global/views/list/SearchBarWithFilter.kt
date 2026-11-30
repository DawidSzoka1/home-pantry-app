package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R
import com.dawid.frontend.global.views.searchBar.FilterBottomSheet
import com.dawid.frontend.global.views.searchBar.SortBottomSheet
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import androidx.compose.runtime.snapshotFlow

@OptIn(FlowPreview::class)
@Composable
fun SearchBarWithFilter(
    modifier: Modifier = Modifier,
    sortConfig: SortConfig = SortConfig(),
    filterConfig: FilterConfig = FilterConfig(),
    onSortChanged: (String) -> Unit = {},
    onFilterChanged: (String, Any?) -> Unit = { _, _ -> },
    onClearFilters: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    showSearch: Boolean = true,
    showSort: Boolean = true,
    showFilter: Boolean = true
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery) {
        snapshotFlow { searchQuery }
            .debounce(400)
            .collect { text ->
                if (text.length >= 2 || text.isEmpty()) {
                    onSearch(text)
                }
            }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.textSecondary
                    )
                },
                placeholder = {
                    Text(
                        stringResource(R.string.search_placeholder),
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    cursorColor = CustomFrontendTheme.colors.accent,
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                    focusedContainerColor = CustomFrontendTheme.colors.itemCard,
                    unfocusedContainerColor = CustomFrontendTheme.colors.itemCard
                )
            )
        }

        if (showSort && sortConfig.options.isNotEmpty()) {
            val hasSortSelected = sortConfig.selectedKey.isNotBlank()

            OutlinedIconButton(
                onClick = { showSortSheet = true }
            ) {
                Icon(
                    imageVector = Icons.Outlined.SwapVert,
                    contentDescription = stringResource(R.string.sort),
                    tint = if (hasSortSelected) CustomFrontendTheme.colors.accent
                    else CustomFrontendTheme.colors.textSecondary
                )
            }
        }

        if (showFilter && filterConfig.items.isNotEmpty()) {
            val activeCount = filterConfig.activeCount

            BadgedBox(
                badge = {
                    if (activeCount > 0) {
                        Badge(
                            containerColor = CustomFrontendTheme.colors.accent
                        ) {
                            Text(activeCount.toString())
                        }
                    }
                }
            ) {
                OutlinedIconButton(
                    onClick = { showFilterSheet = true }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = stringResource(R.string.filter),
                        tint = if (activeCount > 0) CustomFrontendTheme.colors.accent
                        else CustomFrontendTheme.colors.textSecondary
                    )
                }
            }
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            sortConfig = sortConfig,
            onOptionSelected = onSortChanged,
            onDismiss = { showSortSheet = false }
        )
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            filterConfig = filterConfig,
            onFilterChanged = onFilterChanged,
            onClearFilters = onClearFilters,
            onDismiss = { showFilterSheet = false }
        )
    }
}

@OptIn(FlowPreview::class)
@Composable
fun SimpleSearchBar(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {}
) {
    SearchBarWithFilter(
        modifier = modifier,
        onSearch = onSearch,
        showSort = false,
        showFilter = false
    )
}
