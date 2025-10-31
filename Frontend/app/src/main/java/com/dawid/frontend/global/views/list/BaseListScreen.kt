package com.dawid.frontend.global.views.list

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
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
    noinline cardCompose: @Composable (item: T, modifier: Modifier, onClick: () -> Unit) -> Unit,
    noinline onEmptyButtonClick: (() -> Unit)? = null,
    isEmpty: Boolean = true,
    navController: NavController = rememberNavController(),
    noinline onAddClick: () -> Unit = {}
) {

    BaseScreen(
        primaryScreenName = screenTitle,
        navController = navController,
        topTitle = screenTitle,
        content = { modifier ->
            SearchBarWithFilter(modifier)
            Spacer(Modifier.height(20.dp))
            if (!isEmpty) BaseDataColumn(data, modifier, cardCompose) else EmptyList(
                modifier = modifier,
                title = title,
                description = description,
                buttonText = buttonText,
                icon = icon,
                onButtonClick = onEmptyButtonClick
            )
        },
        onAddClick = onAddClick
    )
}