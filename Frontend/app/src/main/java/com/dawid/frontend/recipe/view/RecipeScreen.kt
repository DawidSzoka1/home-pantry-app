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
import com.dawid.frontend.global.views.list.PaginatedListScreen
import com.dawid.frontend.global.views.searchBar.SimpleFilterBar
import com.dawid.frontend.global.views.searchBar.SortBar
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.controller.RecipeViewModel

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    recipeViewModel.getString = { it -> context.getString(it) }
    val uiState by recipeViewModel.uiState.collectAsState()

    val sortOptions = listOf(
        "Alfabetycznie (A-Z)",
        "Czas przygotowania (rosnąco)",
        "Czas przygotowania (malejąco)",
        "Data dodania (najnowsze)",
        "Data dodania (najstarsze)"
    )
    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (uiState.needsRefresh) {
            recipeViewModel.loadItems()
        }
    }

    PaginatedListScreen(
        state = uiState,
        screenTitle = stringResource(R.string.recipe),
        emptyTitle = stringResource(R.string.empty_recipe_title),
        emptyDescription = stringResource(R.string.empty_recipe_description),
        emptyButtonText = stringResource(R.string.empty_recipe_button),
        emptyIcon = Icons.Outlined.RestaurantMenu,
        cardCompose = { recipe, modifier, onClick ->
            RecipeItemCard(recipe, onClick)
        },
        detailsScreen = Screen.RecipeDetails,
        onLoadMore = { recipeViewModel.loadMoreItems() },
        onClearError = { recipeViewModel.clearError() },
        onRetry = { recipeViewModel.loadItems(forceRefresh = true) },
        navController = navController,
        onEmptyButtonClick = { navController.navigate(Screen.RecipeAdd.route) },
        onAddClick = { navController.navigate(route = Screen.RecipeAdd.route) },
        onSortClick = { showSortSheet = true },
        onFilterClick = { showFilterSheet = true },
        itemKey = { recipe: Recipe -> recipe.id.toString() }
    )

//    if (showSortSheet) {
//        SortBar(
//            options = sortOptions,
//            selectedOption = uiState.sortBy,
//            onOptionSelected = { selected ->
//                recipeViewModel.onSortChanged(selected)
//            },
//            onDismiss = { showSortSheet = false }
//        )
//    }
//
//    if (showFilterSheet) {
//        SimpleFilterBar(
//            title = "Filtruj przepisy",
//            filterLabel = "Tylko dostępne (posiadane składniki)",
//            isFilterEnabled = uiState.filterOnlyAvailable,
//            onFilterChanged = { enabled ->
//                recipeViewModel.onFilterChanged(enabled)
//            },
//            onDismiss = { showFilterSheet = false }
//        )
//    }
}
