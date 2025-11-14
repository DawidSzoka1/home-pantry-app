package com.dawid.frontend.global.views.list


import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce

@OptIn(FlowPreview::class)
@Composable
fun SearchBarWithFilter(
    modifier: Modifier,
    onSortClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onSearch: (String) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchQuery) {
        snapshotFlow { searchQuery }
            .debounce(400)
            .collect { text ->
                if (text.length >= 2) {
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

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = { Text("Szukaj...") },
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        OutlinedIconButton(
            onClick = { onSortClick() },
        ) {
            Icon(
                Icons.Outlined.SwapVert,
                contentDescription = "Sort",
                tint = CustomFrontendTheme.colors.accent
            )
        }
        OutlinedIconButton(
            onClick = { onFilterClick() },
        ) {
            Icon(
                Icons.Outlined.Tune,
                contentDescription = "Filtr",
                tint = CustomFrontendTheme.colors.accent
            )
        }
    }
}
