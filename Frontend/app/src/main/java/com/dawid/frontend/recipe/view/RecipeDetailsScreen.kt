package com.dawid.frontend.recipe.view

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawid.frontend.global.views.list.ImageIconSection
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.controller.RecipeDetailsViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText
import com.dawid.frontend.R
import androidx.compose.ui.res.stringResource


@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    navController: NavController,
    viewModel: RecipeDetailsViewModel
) {
    val context = LocalContext.current
    viewModel.getString = { it -> context.getString(it) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.loadItem(recipeId)
    }

    // TODO: Replace with actual ingredients from API when available
    val ingredients = remember {
        listOf(
            "Makaron spaghetti" to "400 g",
            "Boczek (Guanciale)" to "150 g",
            "Żółtka jaj" to "4 szt.",
            "Ser Pecorino Romano" to "50 g",
            "Świeżo mielony pieprz" to "do smaku"
        )
    }

    val recipe = uiState.item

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
                                onClick = { viewModel.loadItem(recipeId) },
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

                            // Cook time info
                            recipe.cookTimeMinutes?.let { cookTime ->
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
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

                            Text(
                                text = stringResource(R.string.ingredients),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }

                        items(ingredients) { (name, amount) ->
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
                                    fontWeight = FontWeight.Medium
                                )
                                Text(amount, color = CustomFrontendTheme.colors.textSecondary)
                            }
                        }
                    }
                }
            }
        },
        topBar = { SimpleTopBar(navController, stringResource(R.string.recipe_details)) },
        bottomBar = {
            if (recipe != null) {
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
                            .weight(1f)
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

                    Button(
                        onClick = { /* TODO: Start cooking mode */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CustomFrontendTheme.colors.accent,
                            contentColor = WhiteText
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.PlayCircle, contentDescription = stringResource(R.string.execute))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.execute))
                    }
                }
            }
        },
    )
}
