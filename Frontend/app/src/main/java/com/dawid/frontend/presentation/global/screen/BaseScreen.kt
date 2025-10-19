package com.dawid.frontend.presentation.global.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.dawid.frontend.presentation.global.TopBar
import com.dawid.frontend.ui.theme.LocalFrontendColors


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    primaryScreenName: String,
    navController: NavController,
    topTitle: String,
    content: @Composable (Modifier) -> Unit,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null
) {
    val colors = LocalFrontendColors.current
    Scaffold(
        containerColor = colors.background,
        topBar = (topBar
            ?: {
                TopBar(
                    { navController.popBackStack() },
                    topTitle,
                    colors.itemCard,
                    colors.defaultText,
                    colors.textPrimary
                )
            }),
        bottomBar = (bottomBar
            ?: {
                BottomNav(
                    primary = colors.textPrimary,
                    background = colors.itemCard,
                    secondary = colors.textSecondary,
                    primaryScreenName = primaryScreenName,
                    navController = navController
                )
            })
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}