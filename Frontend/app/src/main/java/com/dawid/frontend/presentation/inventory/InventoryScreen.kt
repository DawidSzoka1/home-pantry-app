package com.dawid.frontend.presentation.inventory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R
import com.dawid.frontend.presentation.global.screen.BaseDataColumn
import com.dawid.frontend.presentation.global.screen.BaseScreen
import com.dawid.frontend.ui.theme.LocalFrontendColors


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    navController: NavController = rememberNavController()
) {
    val colors = LocalFrontendColors.current

    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
    LaunchedEffect(Unit) {
        inventoryViewModel.loadData()
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.inventory),
        topTitle = stringResource(R.string.inventories),
        navController = navController,
        content = { modifier ->
            BaseDataColumn(
                emptyText = stringResource(R.string.inventory_empty),
                data = inventoryState.data,
                modifier = modifier
            ) { inventory, onClick ->
                InventoryCard(
                    inventory,
                    cardColor = colors.itemCard,
                    iconBg = colors.iconBg,
                    textColor = colors.defaultText,
                    subtextColor = colors.textSecondary)
            }
        }
    )
}