package com.dawid.frontend.global.views.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dawid.frontend.global.views.menu.MenuContent
import com.dawid.frontend.global.views.topBar.TopBarWithAdd
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    navController: NavController,
    primaryScreenName: String = "",
    topTitle: String = "",
    content: @Composable (Modifier) -> Unit,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    onAddClick: () -> Unit = {},
    extraTopBarAction: (@Composable () -> Unit)? = null
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MenuContent(
                currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route,
                navController = navController
            )
        }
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
                        onAddClick = onAddClick,
                        secondaryAction = extraTopBarAction
                    )
                }),
            bottomBar = (bottomBar
                ?: {
                    BottomNav(
                        primary = CustomFrontendTheme.colors.accent,
                        background = CustomFrontendTheme.colors.itemCard,
                        secondary = CustomFrontendTheme.colors.textSecondary,
                        primaryScreenName = primaryScreenName,
                        navController = navController,
                        scope = scope,
                        drawerState = drawerState
                    )
                })
        ) { innerPadding ->
            content(Modifier.padding(innerPadding))
        }

    }
}
