package com.dawid.frontend.recipe.view

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dawid.frontend.global.views.list.ImageIconSection
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.controller.RecipeDetailsViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import androidx.compose.ui.res.stringResource


@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    navController: NavController,
    viewModel: RecipeDetailsViewModel
) {
    val context = LocalContext.current
    viewModel.getString = { context.getString(it) }
    val uiState by viewModel.uiState.collectAsState()
    val isOwnRecipe by viewModel.isOwnRecipe.collectAsState()
    val similarRecipes by viewModel.similarRecipes.collectAsState()
    val isLoadingSimilar by viewModel.isLoadingSimilar.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.loadRecipe(recipeId)
    }

    // Check ownership and load similar recipes once recipe is loaded
    LaunchedEffect(uiState.item) {
        if (uiState.item != null) {
            viewModel.checkOwnership()
            viewModel.loadSimilarRecipes(recipeId.toInt())
        }
    }

    val recipe = uiState.item
    val ingredients = recipe?.ingredients ?: emptyList()

    BaseScreen(
        navController = navController,
        content = { modifier ->
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                }

                uiState.error != null -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = uiState.error ?: stringResource(R.string.error_occurred),
                                color = CustomFrontendTheme.colors.defaultText
                            )
                            Button(
                                onClick = { viewModel.loadRecipe(recipeId) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CustomFrontendTheme.colors.accent
                                )
                            ) {
                                Text(stringResource(R.string.try_again))
                            }
                        }
                    }
                }

                recipe != null -> {
                    LazyColumn(
                        modifier = modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        item {
                            ImageIconSection(
                                icon = Icons.Default.RamenDining,
                                image = recipe.imageUrl,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)),
                                iconModifier = Modifier.fillMaxSize()
                            )

                            Text(
                                text = recipe.name,
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )

                            recipe.description?.let { description ->
                                Text(
                                    text = description,
                                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f),
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            // Info chips row (cook time + servings)
                            val hasInfo = recipe.cookTimeMinutes != null || recipe.servings != null
                            if (hasInfo) {
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    recipe.cookTimeMinutes?.let { cookTime ->
                                        Row(
                                            modifier = Modifier
                                                .background(
                                                    CustomFrontendTheme.colors.accent.copy(alpha = 0.1f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(R.string.preparation_time, cookTime),
                                                color = CustomFrontendTheme.colors.accent,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    recipe.servings?.let { servings ->
                                        Row(
                                            modifier = Modifier
                                                .background(
                                                    CustomFrontendTheme.colors.accent.copy(alpha = 0.1f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(R.string.servings_count, servings),
                                                color = CustomFrontendTheme.colors.accent,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            // Ingredients header
                            Text(
                                text = stringResource(R.string.ingredients),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }

                        if (ingredients.isEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.no_ingredients),
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            items(ingredients) { ingredient ->
                                val name = ingredient.productDetails?.name
                                    ?: stringResource(R.string.no_name)
                                val unitAbbr = ingredient.unit?.abbreviation ?: ""
                                val amountStr = if (ingredient.amount == ingredient.amount.toLong().toDouble()) {
                                    ingredient.amount.toLong().toString()
                                } else {
                                    ingredient.amount.toString()
                                }
                                val quantityText = "$amountStr $unitAbbr".trim()

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .background(
                                            CustomFrontendTheme.colors.itemCard,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        name,
                                        color = CustomFrontendTheme.colors.defaultText,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        quantityText,
                                        color = CustomFrontendTheme.colors.textSecondary
                                    )
                                }
                            }
                        }

                        // Similar recipes section
                        item {
                            SimilarRecipesSection(
                                similarRecipes = similarRecipes,
                                isLoading = isLoadingSimilar,
                                navController = navController
                            )
                        }
                    }
                }
            }
        },
        topBar = { SimpleTopBar(navController, stringResource(R.string.recipe_details)) },
        bottomBar = {
            if (recipe != null && isOwnRecipe) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CustomFrontendTheme.colors.background)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { /* TODO: Navigate to edit screen */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f),
                            contentColor = CustomFrontendTheme.colors.defaultText
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.edit))
                    }
                }
            }
        },
    )
}

@Composable
private fun SimilarRecipesSection(
    similarRecipes: List<com.dawid.frontend.recipe.Recipe>,
    isLoading: Boolean,
    navController: NavController
) {
    if (isLoading || similarRecipes.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.similar_recipes),
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = CustomFrontendTheme.colors.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(similarRecipes, key = { it.id ?: 0 }) { recipe ->
                    SimilarRecipeCard(
                        recipe = recipe,
                        onClick = {
                            recipe.id?.let {
                                navController.navigate(Screen.RecipeDetails.route + "/$it")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilarRecipeCard(
    recipe: com.dawid.frontend.recipe.Recipe,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
    ) {
        if (recipe.imageUrl != null) {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f)
                    .background(CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.RamenDining,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = CustomFrontendTheme.colors.textSecondary
                )
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                recipe.name,
                color = CustomFrontendTheme.colors.defaultText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            recipe.cookTimeMinutes?.let { time ->
                Text(
                    stringResource(R.string.preparation_time, time),
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent,
                    contentColor = WhiteText
                ),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    stringResource(R.string.see_recipe),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
