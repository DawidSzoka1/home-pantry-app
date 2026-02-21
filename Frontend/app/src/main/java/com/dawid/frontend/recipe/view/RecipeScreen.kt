package com.dawid.frontend.recipe.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.PaginatedListScreen
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    val uiState by recipeViewModel.uiState.collectAsState()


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
            RecipeItemCard(recipe, modifier, onClick)
        },
        detailsScreen = Screen.RecipeDetails,
        onLoadMore = { recipeViewModel.loadMoreItems() },
        onClearError = { recipeViewModel.clearError() },
        onRetry = { recipeViewModel.loadItems(forceRefresh = true) },
        navController = navController,
        onEmptyButtonClick = { navController.navigate(Screen.RecipeAdd.route) },
        onAddClick = { navController.navigate(route = Screen.RecipeAdd.route) },
        extraTopBarAction = {
            IconButton(onClick = { navController.navigate(Screen.RecipeGenerate.route) }) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = stringResource(R.string.recipe_generator_title),
                    tint = CustomFrontendTheme.colors.accent
                )
            }
        },
        onSearch = { query -> recipeViewModel.onSearchChanged(query) },
        onSortChanged = { sortKey -> recipeViewModel.onSortChanged(sortKey) },
        onFilterChanged = { key, value -> recipeViewModel.onFilterChanged(key, value) },
        onClearFilters = { recipeViewModel.clearFilters() },
        itemKey = { recipe: Recipe -> recipe.id.toString() }
    )


}
