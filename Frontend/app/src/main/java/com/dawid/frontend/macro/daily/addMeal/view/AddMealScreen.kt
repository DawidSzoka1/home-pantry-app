package com.dawid.frontend.macro.daily.addMeal.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealTab
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealViewModel
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    viewModel: AddMealViewModel,
    inventoryItemViewModel: InventoryItemViewModel,
    recipeViewModel: RecipeViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadInitialData()
    }

    // Keep shared InventoryItemViewModel fresh for product list tab
    val inventoryState by inventoryItemViewModel.groupedUiState.collectAsState()

    LaunchedEffect(inventoryState.needsRefresh) {
        if (inventoryState.needsRefresh) {
            inventoryItemViewModel.loadItems()
        }
    }

    // Navigate back on success
    LaunchedEffect(state.submitSuccess) {
        if (state.submitSuccess) {
            navController.previousBackStackEntry?.savedStateHandle?.set("meal_added", true)
            navController.popBackStack()
        }
    }

    Scaffold(
        containerColor = CustomFrontendTheme.colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.add_meal_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.defaultText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CustomFrontendTheme.colors.itemCard,
                    titleContentColor = CustomFrontendTheme.colors.defaultText
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab row
            val tabs = listOf(
                AddMealTab.PRODUCTS to stringResource(R.string.tab_products),
                AddMealTab.RECIPES to stringResource(R.string.tab_recipes),
                AddMealTab.SCAN to stringResource(R.string.tab_scan)
            )
            val selectedIndex = tabs.indexOfFirst { it.first == state.activeTab }

            TabRow(
                selectedTabIndex = selectedIndex,
                containerColor = CustomFrontendTheme.colors.itemCard,
                contentColor = CustomFrontendTheme.colors.accent
            ) {
                tabs.forEachIndexed { index, (tab, label) ->
                    Tab(
                        selected = selectedIndex == index,
                        onClick = { viewModel.selectTab(tab) },
                        text = {
                            Text(
                                label,
                                fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedIndex == index)
                                    CustomFrontendTheme.colors.accent
                                else
                                    CustomFrontendTheme.colors.textSecondary
                            )
                        }
                    )
                }
            }

            // Tab content
            when (state.activeTab) {
                AddMealTab.PRODUCTS -> ProductSelectionTab(
                    inventoryItemViewModel = inventoryItemViewModel,
                    state = inventoryState,
                    onProductSelected = { product -> viewModel.selectProduct(product) }
                )
                AddMealTab.RECIPES -> RecipeSelectionTab(
                    state = state,
                    viewModel = viewModel
                )
                AddMealTab.SCAN -> ScannerTab(state, viewModel)
            }
        }

        // Confirmation bottom sheet
        if (state.showConfirmation) {
            MealConfirmationSheet(
                state = state,
                viewModel = viewModel,
                onDismiss = { viewModel.dismissConfirmation() }
            )
        }
    }
}
