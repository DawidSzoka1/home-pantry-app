package com.dawid.frontend.recipe.view

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun RecipeDetailsScreen(recipeId: String, navController: NavController, viewModel: RecipeViewModel) {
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

    BaseScreen(
        navController = navController,
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    Image(
                        painter = rememberAsyncImagePainter(
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuAos2NAx_o_McpRgM3acH1MvRNwuGTSEJR-aRx1DBD2JVVdnuLUlqPB6c24lbHToQ2qf0L5zRQy8okX6_CAnokbNdBaYxzLnvm0xbGoSXZkmHdh3tenKn1RK-tCwSqpjFZMS_ZyyE1FQAHjP2JxcWOAuLh74AdJpTyf9EcRam4wg5t6O3Zg9sybjTwI61uamOGmoFJD-WpeTg8HcZJQbPmcQbFIqO27irUOgx5yfiiXM_WlwECmqcXBpChGDt0cmtU2ifLDTIOTiEuY"
                        ),
                        contentDescription = "Spaghetti Carbonara",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Text(
                        text = "Spaghetti Carbonara",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    Text(
                        text = "Klasyczny włoski makaron z kremowym sosem na bazie jajek, boczku i sera Pecorino. " +
                                "Szybkie i niezwykle smaczne danie prosto z Rzymu. Idealny na szybki obiad lub kolację.",
                        color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f),
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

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
                            .background(CustomFrontendTheme.colors.defaultText.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, color = CustomFrontendTheme.colors.defaultText, fontWeight = FontWeight.Medium)
                        Text(amount, color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f))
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
                        contentColor = CustomFrontendTheme.colors.background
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


