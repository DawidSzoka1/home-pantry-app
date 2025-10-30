package com.dawid.frontend.global.views.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.dawid.frontend.global.views.topBar.TopBarWithAdd
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    navController: NavController,
    primaryScreenName: String = "",
    topTitle: String = "",
    content: @Composable (Modifier) -> Unit,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null
) {
    Scaffold(
        containerColor = CustomFrontendTheme.colors.background,
        topBar = (topBar
            ?: {
                TopBarWithAdd(
                    { navController.popBackStack() },
                    topTitle,
                    CustomFrontendTheme.colors.itemCard,
                    CustomFrontendTheme.colors.defaultText,
                    CustomFrontendTheme.colors.textPrimary
                )
            }),
        bottomBar = (bottomBar
            ?: {
                BottomNav(
                    primary = CustomFrontendTheme.colors.accent,
                    background = CustomFrontendTheme.colors.itemCard,
                    secondary = CustomFrontendTheme.colors.textSecondary,
                    primaryScreenName = primaryScreenName,
                    navController = navController
                )
            })
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}