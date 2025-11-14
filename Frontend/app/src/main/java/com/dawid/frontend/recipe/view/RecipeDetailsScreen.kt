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
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText


@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    navController: NavController,
    viewModel: RecipeViewModel
) {
    val context = LocalContext.current
    viewModel.getString = { it -> context.getString(it) }
    val recipeUiState by viewModel.recipeState.collectAsState()
    LaunchedEffect(recipeId) {
        viewModel.getRecipe(recipeId)
    }
    val ingredients = remember {
        listOf(
            "Makaron spaghetti" to "400 g",
            "Boczek (Guanciale)" to "150 g",
            "Żółtka jaj" to "4 szt.",
            "Ser Pecorino Romano" to "50 g",
            "Świeżo mielony pieprz" to "do smaku"
        )
    }
    val recipeDetails: Recipe? = recipeUiState.recipeDetails
    BaseScreen(
        navController = navController,
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    ImageIconSection(
                        icon = Icons.Default.RamenDining,
                        image = recipeDetails?.imageUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)),
                        iconModifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = recipeDetails?.name ?: "",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    recipeDetails?.description?.let {
                        Text(
                            text = it,
                            color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f),
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    Text(
                        text = "Składniki",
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
        },
        topBar = { SimpleTopBar(navController, "Szczegół przepisu") },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CustomFrontendTheme.colors.background)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f),
                        contentColor = CustomFrontendTheme.colors.defaultText
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edytuj")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edytuj")
                }

                Button(
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CustomFrontendTheme.colors.accent,
                        contentColor = WhiteText
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.PlayCircle, contentDescription = "Wykonaj")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Wykonaj")
                }
            }
        },
    )
}


