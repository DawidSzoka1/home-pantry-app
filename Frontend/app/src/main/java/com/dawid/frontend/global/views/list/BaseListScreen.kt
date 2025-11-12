package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseDataColumn
import com.dawid.frontend.global.views.screen.BaseScreen

@Composable
inline fun <reified T> BaseListScreen(
    data: List<T>,
    screenTitle: String,
    title: String,
    description: String,
    buttonText: String,
    icon: ImageVector,
    noinline cardCompose: @Composable (item: T, modifier: Modifier, onClick: (String) -> Unit) -> Unit,
    noinline onEmptyButtonClick: (() -> Unit)? = null,
    isEmpty: Boolean = true,
    navController: NavController = rememberNavController(),
    noinline onAddClick: () -> Unit = {},
    noinline onSortClick: () -> Unit = {},
    noinline onFilterClick: () -> Unit = {},
    noinline onSearch: (String) -> Unit = {},
    detailsScreen: Screen = Screen.Home,
) {

    BaseScreen(
        primaryScreenName = screenTitle,
        navController = navController,
        topTitle = screenTitle,
        content = { modifier ->
            Column(verticalArrangement = Arrangement.Top, modifier = modifier) {
                SearchBarWithFilter(
                    Modifier,
                    onSearch = onSearch,
                    onFilterClick = onFilterClick,
                    onSortClick = onSortClick
                )

                if (!isEmpty) BaseDataColumn(
                    data,
                    modifier = Modifier,
                    cardCompose = cardCompose,
                    navController = navController,
                    detailsScreen = detailsScreen,
                ) else EmptyList(
                    modifier = Modifier,
                    title = title,
                    description = description,
                    buttonText = buttonText,
                    icon = icon,
                    onButtonClick = onEmptyButtonClick
                )
            }
        },
        onAddClick = onAddClick
    )
}