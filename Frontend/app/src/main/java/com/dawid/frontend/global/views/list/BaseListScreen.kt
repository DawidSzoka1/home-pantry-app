package com.dawid.frontend.global.views.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.global.views.screen.BaseScreen

@Composable
fun BaseListScreen(
    screenTitle: String,
    title: String,
    description: String,
    buttonText: String,
    icon: ImageVector,
    notEmptyContent: (@Composable () -> Unit)? = null,
    onEmptyButtonClick: (() -> Unit)? = null,
    isEmpty: Boolean = true,
    navController: NavController = rememberNavController()
) {

    BaseScreen(
        primaryScreenName = screenTitle,
        navController = navController,
        topTitle = screenTitle,
        content = { modifier ->
            SearchBarWithFilter(modifier)
            if (!isEmpty) notEmptyContent?.invoke() else EmptyList(
                modifier = modifier,
                title = title,
                description = description,
                buttonText = buttonText,
                icon = icon,
                onButtonClick = onEmptyButtonClick
            )
        },
    )
}