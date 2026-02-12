package com.dawid.frontend.macro.daily.addMeal.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealState
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealViewModel
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeSelectionTab(
    state: AddMealState,
    viewModel: AddMealViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.recipeSearchQuery,
            onValueChange = { viewModel.onRecipeSearchChanged(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text(stringResource(R.string.search_recipes)) },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CustomFrontendTheme.colors.itemCard,
                unfocusedContainerColor = CustomFrontendTheme.colors.itemCard,
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f),
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText
            )
        )

        when {
            state.isLoadingInitialData -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                }
            }

            state.filteredRecipes.isEmpty() && state.recipeSearchQuery.isNotBlank() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.textSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.no_recipes_found),
                            color = CustomFrontendTheme.colors.textSecondary
                        )
                    }
                }
            }

            state.filteredRecipes.isEmpty() && state.recipeSearchQuery.isBlank() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.RestaurantMenu,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.textSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.no_recipes_found),
                            color = CustomFrontendTheme.colors.textSecondary
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.filteredRecipes, key = { it.id ?: 0 }) { recipe ->
                        RecipeSearchCard(
                            recipe = recipe,
                            onClick = { viewModel.selectRecipe(recipe) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeSearchCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.RestaurantMenu,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row {
                    recipe.servings?.let { servings ->
                        Text(
                            text = "$servings ${stringResource(R.string.servings_consumed).lowercase()}",
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    recipe.ingredients?.let { ingredients ->
                        Text(
                            text = "${ingredients.size} ${stringResource(R.string.ingredients)}",
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            val calories = recipe.totalCalories?.toInt() ?: 0
            if (calories > 0) {
                Text(
                    text = "$calories kcal",
                    color = CustomFrontendTheme.colors.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
