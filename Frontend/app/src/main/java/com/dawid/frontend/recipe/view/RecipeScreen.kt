package com.dawid.frontend.recipe.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.global.views.searchBar.SortBar
import com.dawid.frontend.recipe.controller.RecipeViewModel

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    recipeViewModel.getString = { it -> context.getString(it) }
    val recipeUiState by recipeViewModel.recipeState.collectAsState()
    val sortOptions = listOf(
        "Alfabetycznie (A-Z)",
        "Czas przygotowania (rosnąco)",
        "Czas przygotowania (malejąco)",
        "Data dodania (najnowsze)",
        "Data dodania (najstarsze)"
    )
    var showSortSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (recipeUiState.needRefresh) {
            recipeViewModel.getData()
        }
    }

    BaseListScreen(
        data = recipeUiState.data,
        screenTitle = stringResource(R.string.recipe),
        title = stringResource(R.string.empty_recipe_title),
        description = stringResource(R.string.empty_recipe_description),
        buttonText = stringResource(R.string.empty_recipe_button),
        icon = Icons.Outlined.RestaurantMenu,
        cardCompose = { recipe, modifier, onClick ->
            RecipeItemCard(recipe, onClick)
        },
        onEmptyButtonClick = {},
        isEmpty = recipeUiState.isEmpty,
        navController = navController,
        onAddClick = { navController.navigate(route = Screen.RecipeAdd.route) },
        onSortClick = { showSortSheet = true},
        detailsScreen = Screen.RecipeDetails
    )
    if (showSortSheet) {
        SortBar(
            options = sortOptions,
            selectedOption = recipeUiState.selectedSort,
            onOptionSelected = { selected ->
                recipeViewModel.onSortChanged(selected)
            },
            onDismiss = { showSortSheet = false }
        )
    }
}
