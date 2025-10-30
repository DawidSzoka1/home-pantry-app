package com.dawid.frontend.recipe.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.ProductionQuantityLimits
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.BaseListScreen
import com.dawid.frontend.global.views.searchBar.SearchBar
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.index.view.RecipeCard
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    val recipeUiState by recipeViewModel.recipeState.collectAsState()
    BaseListScreen(
        data = recipeUiState.data,
        screenTitle = stringResource(R.string.recipe),
        title = "Brak przepisów",
        description = "Zacznij od dodania swojego pierwszego przepisu.",
        buttonText = "Dodaj pierwszy przepis",
        icon = Icons.Outlined.RestaurantMenu,
        cardCompose = {recipe, modifier, onClick ->
            RecipeItemCard(recipe)
        },
        onEmptyButtonClick = {},
        isEmpty = true,
        navController = navController
    )
//    BaseScreen(
//        topTitle = stringResource(R.string.recipe),
//        primaryScreenName = stringResource(R.string.recipe),
//        navController = navController,
//        content = { modifier ->
//            Column(
//                modifier = modifier.background(CustomFrontendTheme.colors.background),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Spacer(modifier = Modifier.height(16.dp))
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth(0.9f)
//                ) {
//                    SearchBar(
//                        CustomFrontendTheme.colors.itemCard,
//                        CustomFrontendTheme.colors.textSecondary,
//                        searchTitle = stringResource(R.string.recipe)
//                    )
//                }
//                Spacer(modifier = Modifier.height(16.dp))
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth(0.91f)
//                        .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(8.dp))
//                        .padding(horizontal = 16.dp, vertical = 8.dp),
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween
//                ) {
//                    Column {
//                        Text(
//                            stringResource(R.string.recipe_filter_title),
//                            color = CustomFrontendTheme.colors.defaultText,
//                            fontWeight = FontWeight.Bold
//                        )
//                        Text(
//                            stringResource(R.string.recipe_filter_description),
//                            color = CustomFrontendTheme.colors.textSecondary,
//                            fontSize = 12.sp
//                        )
//                    }
//                }
//
//                LazyColumn(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .background(CustomFrontendTheme.colors.background, RoundedCornerShape(8.dp))
//                ) {
//                    if (recipeUiState.data.isEmpty()) {
//                        item {
//                            Column(
//                                modifier = Modifier
//                                    .fillMaxSize()
//                                    .padding(16.dp),
//                                verticalArrangement = Arrangement.Center,
//                                horizontalAlignment = Alignment.CenterHorizontally
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.SearchOff,
//                                    contentDescription = null,
//                                    tint = CustomFrontendTheme.colors.textSecondary,
//                                    modifier = Modifier.size(64.dp)
//                                )
//                                Text(
//                                    stringResource(R.string.recipe_empty),
//                                    color = CustomFrontendTheme.colors.defaultText,
//                                    fontSize = 18.sp,
//                                    fontWeight = FontWeight.SemiBold
//                                )
//                                Text(
//                                    stringResource(R.string.recipe_empty_description),
//                                    color = CustomFrontendTheme.colors.textSecondary,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier.padding(top = 4.dp)
//                                )
//                            }
//                        }
//                    } else {
//                        itemsIndexed(recipeUiState.data) { index, recipe ->
//                            RecipeItemCard(recipe = recipe)
//                        }
//                    }
//                }
//            }
//        }
//    )
}