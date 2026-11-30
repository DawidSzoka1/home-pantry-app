package com.dawid.frontend.global.views.menu

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@Composable
fun MenuContent(currentRoute: String?, navController: NavController) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars)
            .width(280.dp)
            .background(CustomFrontendTheme.colors.background)
            .verticalScroll(scroll)
            .padding(bottom = 16.dp)
    ) {
        MenuHeader(navController)

        HorizontalDivider(
            thickness = 0.5.dp,
            color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)
        )

        MenuItem(
            icon = Icons.Outlined.Home,
            label = stringResource(R.string.home),
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigate(route = Screen.Home.route) }
        )
        MenuItem(
            icon = Icons.Outlined.QrCodeScanner,
            label = stringResource(R.string.scan),
            selected = currentRoute == Screen.Scanner.route,
            onClick = { navController.navigate(route = Screen.Scanner.route) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 0.5.dp,
            color = DividerDefaults.color
        )

        MenuItem(
            icon = Icons.Outlined.Warehouse,
            label = stringResource(R.string.inventory),
            selected = currentRoute == Screen.Inventory.route,
            onClick = { navController.navigate(route = Screen.Inventory.route) }
        )
        MenuItem(
            icon = Icons.Outlined.Inventory2,
            label = stringResource(R.string.inventory_item),
            selected = currentRoute == Screen.InventoryItem.route,
            onClick = { navController.navigate(route = Screen.InventoryItem.route) }
        )
        MenuItem(
            icon = Icons.Outlined.History,
            label = stringResource(R.string.inventory_history),
            selected = currentRoute == Screen.InventoryLog.route,
            onClick = { navController.navigate(route = Screen.InventoryLog.route) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 0.5.dp,
            color = DividerDefaults.color
        )

        MenuItem(
            icon = Icons.Outlined.EditNote,
            label = stringResource(R.string.create_recipe),
            selected = currentRoute == Screen.RecipeAdd.route,
            onClick = { navController.navigate(route = Screen.RecipeAdd.route) }
        )
        MenuItem(
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            label = stringResource(R.string.recipe),
            selected = currentRoute == Screen.Recipe.route,
            onClick = { navController.navigate(route = Screen.Recipe.route) }
        )
        MenuItem(
            icon = Icons.Outlined.PieChart,
            label = stringResource(R.string.daily_macro),
            selected = currentRoute == Screen.DailyMacro.route,
            onClick = { navController.navigate(route = Screen.DailyMacro.route) }
        )
        MenuItem(
            icon = Icons.Outlined.BarChart,
            label = stringResource(R.string.macro_history),
            selected = currentRoute == Screen.MacroHistory.route,
            onClick = { navController.navigate(route = Screen.MacroHistory.route) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 0.5.dp,
            color = DividerDefaults.color
        )

        SettingsSection(currentRoute = currentRoute, navController = navController)

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(
            thickness = 0.5.dp,
            color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)
        )

        DrawerLogout(navController)
    }
}