package com.dawid.frontend.recipe.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.recipe.controller.RecipeViewModel

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    val recipeUiState by recipeViewModel.recipeState.collectAsState()
    BaseListScreen(
        data = recipeUiState.data,
        screenTitle = stringResource(R.string.recipe),
        title = stringResource(R.string.empty_recipe_title),
        description = stringResource(R.string.empty_recipe_description),
        buttonText = stringResource(R.string.empty_recipe_button),
        icon = Icons.Outlined.RestaurantMenu,
        cardCompose = { recipe, modifier, onClick ->
            RecipeItemCard(recipe)
        },
        onEmptyButtonClick = {},
        isEmpty = true,
        navController = navController,
        onAddClick = { navController.navigate(route = Screen.RecipeAdd.route) }
    )
}
