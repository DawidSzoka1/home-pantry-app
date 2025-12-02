package com.dawid.frontend.global.views.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.DrawerState
import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun isSelected(name: String, primaryScreenName: String): Boolean {
    return name == primaryScreenName
}

@Composable
fun BottomNav(
    primary: Color,
    background: Color,
    secondary: Color,
    primaryScreenName: String,
    navController: NavController = rememberNavController(),
    scope: CoroutineScope = rememberCoroutineScope(),
    drawerState: DrawerState,

    ) {
    val home = stringResource(R.string.home)
    val scan = stringResource(R.string.scan)
    val inventory = stringResource(R.string.inventory)
    val recipe = stringResource(R.string.recipe)
    val menu = "Menu"
    val isMenuOnlyInMenu =
        home != primaryScreenName && scan != primaryScreenName && inventory != primaryScreenName && recipe != primaryScreenName
    NavigationBar(containerColor = background) {
        BottomNavItem(
            home,
            Icons.Outlined.Home,
            secondary,
            isSelected(home, primaryScreenName),
            primary
        ) { navController.navigate(route = Screen.Home.route) }
        BottomNavItem(
            scan,
            Icons.Outlined.QrCodeScanner,
            secondary,
            isSelected(scan, primaryScreenName),
            primary
        ) { navController.navigate(route = Screen.Scanner.route) }
        BottomNavItem(
            recipe,
            Icons.AutoMirrored.Outlined.MenuBook,
            secondary,
            isSelected(recipe, primaryScreenName),
            primary
        ) { navController.navigate(route = Screen.Recipe.route) }
        BottomNavItem(
            inventory,
            Icons.Outlined.Inventory2,
            secondary,
            isSelected(inventory, primaryScreenName),
            primary
        ) { navController.navigate(route = Screen.Inventory.route) }
        BottomNavItem(
            menu,
            Icons.Outlined.Menu,
            secondary,
            isMenuOnlyInMenu,
            primary
        ) { scope.launch { drawerState.open() } }
    }
}