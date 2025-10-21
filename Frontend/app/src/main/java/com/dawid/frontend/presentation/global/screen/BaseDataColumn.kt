package com.dawid.frontend.presentation.global.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors

@Composable
inline fun <reified T> BaseDataColumn(
    emptyText: String,
    data: List<T>,
    modifier: Modifier,
    noinline cardCompose: @Composable (item: T, onClick: () -> Unit) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (data.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background),
                contentAlignment = Alignment.Center
            ) {
                Text(emptyText, color = CustomFrontendTheme.colors.defaultText)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = data,
                    key = { it.hashCode() }
                ) { item ->
                    cardCompose(item) {}
                }
            }
        }
    }
}