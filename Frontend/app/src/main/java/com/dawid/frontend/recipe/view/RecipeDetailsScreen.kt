package com.dawid.frontend.recipe.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.global.views.list.ImageIconSection
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.NutritionInfo
import com.dawid.frontend.recipe.IngredientNutrition
import com.dawid.frontend.recipe.controller.RecipeDetailsViewModel
import com.dawid.frontend.recipe.controller.UseRecipeState
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.daily.addMeal.view.NutritionPreviewCard
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.dawid.frontend.recipe.RecipeAvailability
import com.dawid.frontend.ui.theme.BlueAccent
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.TealAccent
import com.dawid.frontend.ui.theme.WarningOrange
import com.dawid.frontend.ui.theme.WhiteText
import com.dawid.frontend.ui.theme.YellowAccent
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Warning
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
    val showUseRecipeSheet by viewModel.showUseRecipeSheet.collectAsState()
    val useRecipeState by viewModel.useRecipeState.collectAsState()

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
                        item(key = "header") {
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

                            // Availability banner
                            recipe.availability?.let { availability ->
                                AvailabilityBanner(availability)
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
                            item(key = "no_ingredients") {
                                Text(
                                    text = stringResource(R.string.no_ingredients),
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            items(ingredients, key = { "ing_${it.id}" }) { ingredient ->
                                val name = ingredient.productDetails?.name
                                    ?: stringResource(R.string.no_name)
                                val unitAbbr = ingredient.unit?.abbreviation ?: ""
                                val amountStr = if (ingredient.amount == ingredient.amount.toLong().toDouble()) {
                                    ingredient.amount.toLong().toString()
                                } else {
                                    ingredient.amount.toString()
                                }
                                val quantityText = "$amountStr $unitAbbr".trim()

                                val ingredientAvail = recipe.availability?.ingredients
                                    ?.find { it.ingredientId == ingredient.id }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .background(
                                            CustomFrontendTheme.colors.itemCard,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Availability dot
                                        ingredientAvail?.let { avail ->
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(
                                                        if (avail.isAvailable) SuccessGreen else ErrorRed,
                                                        CircleShape
                                                    )
                                            )
                                            Spacer(Modifier.width(8.dp))
                                        }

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

                                    // Missing amount info
                                    ingredientAvail?.let { avail ->
                                        if (!avail.isAvailable) {
                                            Text(
                                                text = stringResource(
                                                    R.string.missing_amount_label,
                                                    String.format("%.0f", avail.missingAmount)
                                                ),
                                                color = ErrorRed,
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(
                                                    start = if (ingredientAvail != null) 16.dp else 0.dp,
                                                    top = 4.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Nutrition section
                        recipe.nutrition?.let { nutrition ->
                            item(key = "nutrition_per_serving") {
                                NutritionPerServingSection(nutrition)
                            }
                            item(key = "ingredient_nutrition") {
                                IngredientNutritionSection(nutrition.ingredients)
                            }
                        }

                        // Similar recipes section
                        item(key = "similar_recipes") {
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
            if (recipe != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CustomFrontendTheme.colors.background)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.showUseRecipe() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CustomFrontendTheme.colors.accent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Restaurant, contentDescription = stringResource(R.string.cook_recipe))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.cook_recipe))
                    }
                    if (isOwnRecipe) {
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
                    }
                }
            }
        },
    )

    // Use Recipe bottom sheet
    if (showUseRecipeSheet) {
        UseRecipeSheet(
            state = useRecipeState,
            recipeName = recipe?.name ?: "",
            onDismiss = { viewModel.dismissUseRecipe() },
            onServingsChange = { viewModel.updateUseRecipeServings(it) },
            onMealTypeChange = { viewModel.updateUseRecipeMealType(it) },
            onToggleDeduction = { viewModel.toggleUseRecipeDeduction() },
            onSubmit = { viewModel.submitUseRecipe() }
        )
    }

    // Handle success
    LaunchedEffect(useRecipeState.submitSuccess) {
        if (useRecipeState.submitSuccess) {
            com.dawid.frontend.global.views.snackbar.SnackbarManager.showMessage(
                context.getString(R.string.recipe_logged)
            )
            viewModel.dismissUseRecipe()
        }
    }
}

@Composable
private fun AvailabilityBanner(availability: RecipeAvailability) {
    val bgColor = if (availability.canMake) SuccessGreen else ErrorRed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(bgColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (availability.canMake) Icons.Outlined.CheckCircle
                          else Icons.Outlined.Warning,
            contentDescription = null,
            tint = bgColor
        )
        Text(
            text = if (availability.canMake) stringResource(R.string.all_ingredients_available)
                   else stringResource(R.string.missing_ingredients_message, availability.missingIngredientsCount),
            color = CustomFrontendTheme.colors.defaultText
        )
    }
}

@Composable
private fun NutritionPerServingSection(nutrition: NutritionInfo) {
    val ps = nutrition.perServing

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = stringResource(R.string.nutrition_per_serving),
        color = CustomFrontendTheme.colors.defaultText,
        fontWeight = FontWeight.Bold,
        fontSize = MaterialTheme.typography.titleLarge.fontSize,
        modifier = Modifier.padding(horizontal = 16.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Main macros row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NutritionBox(
            value = ps.calories.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.calories),
            unit = "kcal",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        NutritionBox(
            value = ps.protein.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.protein_label),
            unit = "g",
            color = BlueAccent,
            modifier = Modifier.weight(1f)
        )
        NutritionBox(
            value = ps.fat.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.fats_label),
            unit = "g",
            color = YellowAccent,
            modifier = Modifier.weight(1f)
        )
        NutritionBox(
            value = ps.carbohydrates.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.carbs_label),
            unit = "g",
            color = TealAccent,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Secondary macros row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NutritionBox(
            value = ps.sugar.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.details_sugar),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        NutritionBox(
            value = ps.fiber.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.details_fiber),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        NutritionBox(
            value = ps.salt.toDoubleOrNull()?.toInt()?.toString() ?: "0",
            label = stringResource(R.string.salt_label),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Health score badge
    HealthScoreBadge(
        grade = nutrition.healthGrade,
        score = nutrition.healthScore
    )
}

@Composable
private fun NutritionBox(
    value: String,
    label: String,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$value$unit",
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun HealthScoreBadge(grade: String, score: Int) {
    val gradeColor = when (grade.uppercase()) {
        "A" -> SuccessGreen
        "B" -> Color(0xFF8BC34A)
        "C" -> Color(0xFFFFC107)
        "D" -> WarningOrange
        "E" -> ErrorRed
        else -> CustomFrontendTheme.colors.textSecondary
    }
    val progress = (score / 100f).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(gradeColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Grade letter
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(gradeColor.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = grade.uppercase(),
                color = gradeColor,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.health_score_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = "$score/100",
                    color = gradeColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = gradeColor,
                trackColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f),
            )
        }
    }
}

@Composable
private fun IngredientNutritionSection(ingredients: List<IngredientNutrition>) {
    if (ingredients.isEmpty()) return

    var expanded by remember { mutableStateOf(false) }

    Spacer(modifier = Modifier.height(16.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.ingredient_nutrition),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary
            )
        }

        // Collapsible content
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                ingredients.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)
                        )
                    }
                    IngredientNutritionItem(item)
                }
            }
        }
    }
}

@Composable
private fun IngredientNutritionItem(item: IngredientNutrition) {
    val cals = item.calories.toDoubleOrNull()?.toInt() ?: 0
    val prot = item.protein.toDoubleOrNull()?.toInt() ?: 0
    val fat = item.fat.toDoubleOrNull()?.toInt() ?: 0
    val carbs = item.carbohydrates.toDoubleOrNull()?.toInt() ?: 0

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.productName,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${item.amount} ${item.unit}".trim(),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${cals} kcal",
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "${stringResource(R.string.protein_label)}: ${prot}g",
                color = BlueAccent,
                fontSize = 12.sp
            )
            Text(
                text = "${stringResource(R.string.fats_label)}: ${fat}g",
                color = YellowAccent,
                fontSize = 12.sp
            )
            Text(
                text = "${stringResource(R.string.carbs_label)}: ${carbs}g",
                color = TealAccent,
                fontSize = 12.sp
            )
        }
    }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UseRecipeSheet(
    state: UseRecipeState,
    recipeName: String,
    onDismiss: () -> Unit,
    onServingsChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onToggleDeduction: () -> Unit,
    onSubmit: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CustomFrontendTheme.colors.itemCard,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CustomFrontendTheme.colors.textSecondary) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = recipeName,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Servings input
            OutlinedTextField(
                value = state.servings,
                onValueChange = onServingsChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.use_recipe_servings)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f),
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                    focusedLabelColor = CustomFrontendTheme.colors.accent,
                    unfocusedLabelColor = CustomFrontendTheme.colors.textSecondary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Meal type selector
            Text(
                stringResource(R.string.select_meal_type),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    val label = when (mealType) {
                        MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
                        MealType.LUNCH -> stringResource(R.string.meal_lunch)
                        MealType.DINNER -> stringResource(R.string.meal_dinner)
                        MealType.SNACK -> stringResource(R.string.meal_snack)
                    }
                    FilterChip(
                        selected = state.mealType == mealType,
                        onClick = { onMealTypeChange(mealType) },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CustomFrontendTheme.colors.accent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Deduct from inventory toggle
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDeduction() }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.deduct_inventory_toggle),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Switch(
                    checked = state.deductFromInventory,
                    onCheckedChange = { onToggleDeduction() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CustomFrontendTheme.colors.accent
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nutrition preview
            Text(
                stringResource(R.string.nutrition_preview),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            NutritionPreviewCard(
                calories = state.previewCalories,
                protein = state.previewProtein,
                fat = state.previewFat,
                carbs = state.previewCarbs
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit button
            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !state.isSubmitting && state.servings.toDoubleOrNull() != null && (state.servings.toDoubleOrNull() ?: 0.0) > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.cooking_recipe))
                } else {
                    Text(
                        stringResource(R.string.cook_recipe),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Error
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        }
    }
}
