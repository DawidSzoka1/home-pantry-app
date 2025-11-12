package com.dawid.frontend.global.views.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
inline fun <reified T> BaseDataColumn(
    data: List<T>,
    modifier: Modifier,
    noinline cardCompose: @Composable (item: T, modifier: Modifier, onClick: (String) -> Unit) -> Unit,
    navController: NavController,
    detailsScreen: Screen,
) {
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
            cardCompose(item, modifier) {
                itemId -> navController.navigate(detailsScreen.route + "/$itemId")
            }
        }
    }

}