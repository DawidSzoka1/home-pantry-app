package com.dawid.frontend.presentation.index

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.PersonPinCircle
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.Screen
import com.dawid.frontend.R
import com.dawid.frontend.presentation.global.screen.BaseScreen
import com.dawid.frontend.ui.theme.LocalFrontendColors

@Composable
fun IndexScreen(
    indexViewModel: IndexViewModel = IndexViewModel(),
    navController: NavController = rememberNavController()
) {
    val colors = LocalFrontendColors.current
    val items = listOf(
        IndexItem(
            stringResource(R.string.inventory),
            Icons.Default.Inventory,
            { navController.navigate(route = Screen.Inventory.route) },
            subtitle = stringResource(R.string.inventory)

        ),
        IndexItem(
            stringResource(R.string.inventory_item),
            Icons.Default.Liquor,
            { navController.navigate(route = Screen.InventoryItem.route) },
            subtitle = stringResource(R.string.inventory)
        ),
        IndexItem(
            stringResource(R.string.stats),
            Icons.Default.PieChart,
            {},
            subtitle = stringResource(R.string.inventory)
        ),
        IndexItem(
            stringResource(R.string.settings),
            Icons.Default.Settings,
            { navController.navigate(route = Screen.Setting.route) },
            subtitle = stringResource(R.string.inventory)
        ),
        IndexItem(
            stringResource(R.string.profile),
            Icons.Default.PersonPinCircle,
            {},
            subtitle = stringResource(R.string.inventory)
        ),
        IndexItem(
            stringResource(R.string.recipe),
            Icons.Default.Receipt,
            { navController.navigate(route = Screen.Recipe.route) },
            subtitle = stringResource(R.string.inventory)
        )
    )

    BaseScreen(
        primaryScreenName = stringResource(R.string.home),
        navController = rememberNavController(),
        topTitle = "",
        topBar = {
            IndexTopBar(
                colors.defaultText,
                colors.itemCard
            ) { navController.navigate(Screen.Setting.route) }
        },
        content = { modifier ->
            IndexContent(
                textDefault = colors.defaultText,
                cardColor = colors.itemCard,
                textSecondary = colors.textSecondary,
                accent = colors.accent,
                indexData = items,
                modifier = modifier,
            )
        }
    )
}