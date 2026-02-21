package com.dawid.frontend.inventory.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.global.views.list.PaginatedListContent
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.inventory.controller.InventoryDetailsViewModel
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.responseModel.InventoryActivity
import com.dawid.frontend.inventory.responseModel.InventoryStats
import com.dawid.frontend.inventory.responseModel.NutritionEstimate
import com.dawid.frontend.inventory.responseModel.TopProduct
import com.dawid.frontend.inventoryItem.view.InventoryItemCard
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun InventoryDetailsScreen(
    navController: NavController,
    viewModel: InventoryDetailsViewModel = viewModel()
) {
    val headerState by viewModel.headerState.collectAsState()
    val listState by viewModel.groupedUiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadItems()
    }

    BaseScreen(
        navController = navController,
        topTitle = headerState.inventory?.name ?: stringResource(R.string.inventory_items_title),
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                when {
                    headerState.isLoading && listState.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                    headerState.error != null -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = headerState.error ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { viewModel.refreshAll() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    else -> {
                        PaginatedListContent(
                            state = listState,
                            emptyTitle = stringResource(R.string.inventory_items_empty),
                            emptyDescription = stringResource(R.string.inventory_empty_description),
                            emptyButtonText = stringResource(R.string.add_product),
                            emptyIcon = Icons.Default.Inventory2,
                            itemContent = { item ->
                                InventoryItemCard(
                                    inventoryItem = item,
                                    modifier = Modifier,
                                    onClick = { itemId ->
                                        navController.navigate(Screen.InventoryItemDetails.route + "/$itemId")
                                    }
                                )
                            },
                            onLoadMore = viewModel::loadMoreItems,
                            onClearError = viewModel::clearError,
                            onRetry = { viewModel.loadItems(forceRefresh = true) },
                            onSortChanged = viewModel::onSortChanged,
                            onFilterChanged = viewModel::onFilterChanged,
                            onClearFilters = viewModel::clearFilters,
                            onSearch = viewModel::onSearchChanged,
                            onEmptyButtonClick = {
                                navController.navigate(
                                    Screen.InventoryItemAdd.route + "?inventoryId=${headerState.inventory?.id}"
                                )
                            },
                            itemKey = { it.id ?: 0 },
                            headerContent = {
                                InventoryHeader(
                                    inventory = headerState.inventory,
                                    itemCount = listState.totalItems
                                )
                                headerState.stats?.let { stats ->
                                    InventoryStatsSection(stats = stats)
                                }
                            }
                        )
                    }
                }
            }
        },
        onAddClick = {
            headerState.inventory?.id?.let { id ->
                navController.navigate(Screen.InventoryItemAdd.route + "?inventoryId=$id")
            }
        }
    )
}

@Composable
private fun InventoryHeader(
    inventory: Inventory?,
    itemCount: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        val iconVector: ImageVector = inventory?.iconName?.let {
            IconMapper.getIconByName(it)
        } ?: IconMapper.getIconByName("home")

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = inventory?.name ?: stringResource(R.string.no_name),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText,
            textAlign = TextAlign.Center
        )

        if (!inventory?.description.isNullOrBlank()) {
            Text(
                text = inventory!!.description!!,
                fontSize = 14.sp,
                color = CustomFrontendTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }

        Text(
            text = if (itemCount == 1)
                stringResource(R.string.product_count, itemCount)
            else
                stringResource(R.string.products_count, itemCount),
            fontSize = 14.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(8.dp))
    }
}

// ─── Stats Section ───────────────────────────────────────────

@Composable
private fun InventoryStatsSection(stats: InventoryStats) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary cards row
        SummaryCardsRow(stats)

        // Nearest expiry warning
        stats.summary.nearestExpiringProduct?.let { productName ->
            stats.summary.earliestExpiration?.let { date ->
                NearestExpiryBanner(productName = productName, date = date)
            }
        }

        // Nutrition estimate
        NutritionCard(nutrition = stats.nutritionEstimate)

        // Top products
        if (stats.topProducts.isNotEmpty()) {
            TopProductsCard(products = stats.topProducts)
        }

        // Activity
        ActivityCard(activity = stats.activity)

        // NutriScore distribution
        val totalNutriscore = stats.nutriscoreDistribution.values.sum()
        if (totalNutriscore > 0) {
            NutriScoreCard(distribution = stats.nutriscoreDistribution, total = totalNutriscore)
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ─── Summary Cards ───────────────────────────────────────────

@Composable
private fun SummaryCardsRow(stats: InventoryStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCard(
            value = stats.summary.totalItems.toString(),
            label = stringResource(R.string.stats_total_items),
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            value = stats.summary.uniqueProducts.toString(),
            label = stringResource(R.string.stats_unique_products),
            color = SuccessGreen,
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            value = stats.summary.expiredCount.toString(),
            label = stringResource(R.string.stats_expired),
            color = ErrorRed,
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            value = stats.summary.expiringSoonCount.toString(),
            label = stringResource(R.string.stats_expiring_soon),
            color = WarningOrange,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 12.sp
        )
    }
}

// ─── Nearest Expiry Banner ───────────────────────────────────

@Composable
private fun NearestExpiryBanner(productName: String, date: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WarningOrange.copy(alpha = 0.12f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Warning,
            contentDescription = null,
            tint = WarningOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.stats_nearest_expiry, "$productName ($date)"),
            fontSize = 13.sp,
            color = CustomFrontendTheme.colors.defaultText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ─── Nutrition Card ──────────────────────────────────────────

@Composable
private fun NutritionCard(nutrition: NutritionEstimate) {
    val hasData = nutrition.totalCalories != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.stats_nutrition),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(Modifier.height(12.dp))

        if (!hasData) {
            Text(
                text = stringResource(R.string.stats_no_nutrition_data),
                fontSize = 13.sp,
                color = CustomFrontendTheme.colors.textSecondary
            )
        } else {
            val calories = formatDecimal(nutrition.totalCalories)
            val protein = formatDecimal(nutrition.totalProtein)
            val fat = formatDecimal(nutrition.totalFat)
            val carbs = formatDecimal(nutrition.totalCarbohydrates)

            // Big calorie number
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = calories,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = CustomFrontendTheme.colors.accent
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.stats_kcal),
                    fontSize = 14.sp,
                    color = CustomFrontendTheme.colors.textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Macros row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroItem(
                    label = stringResource(R.string.stats_protein),
                    value = "${protein}g",
                    color = Color(0xFF4CAF50)
                )
                MacroItem(
                    label = stringResource(R.string.stats_fat),
                    value = "${fat}g",
                    color = Color(0xFFFF9800)
                )
                MacroItem(
                    label = stringResource(R.string.stats_carbs),
                    value = "${carbs}g",
                    color = Color(0xFF2196F3)
                )
            }
        }
    }
}

@Composable
private fun MacroItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = CustomFrontendTheme.colors.textSecondary
        )
    }
}

// ─── Top Products Card ───────────────────────────────────────

@Composable
private fun TopProductsCard(products: List<TopProduct>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.stats_top_products),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(Modifier.height(12.dp))

        products.forEachIndexed { index, product ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank number
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CustomFrontendTheme.colors.accent
                    )
                }

                Spacer(Modifier.width(12.dp))

                // Product name
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.productName ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = CustomFrontendTheme.colors.defaultText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${formatDecimal(product.totalQuantity)} ${product.unit ?: ""}",
                        fontSize = 12.sp,
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                }

                // Count badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_items_count, product.itemCount),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CustomFrontendTheme.colors.accent
                    )
                }
            }
        }
    }
}

// ─── Activity Card ───────────────────────────────────────────

@Composable
private fun ActivityCard(activity: InventoryActivity) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.stats_activity),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActivityItem(
                icon = Icons.Outlined.Add,
                value = activity.itemsAddedLast30Days.toString(),
                label = stringResource(R.string.stats_added),
                color = SuccessGreen
            )
            ActivityItem(
                icon = Icons.Outlined.Delete,
                value = activity.itemsRemovedLast30Days.toString(),
                label = stringResource(R.string.stats_removed),
                color = ErrorRed
            )
            ActivityItem(
                icon = Icons.Outlined.MenuBook,
                value = activity.recipesUsedLast30Days.toString(),
                label = stringResource(R.string.stats_recipes_used),
                color = CustomFrontendTheme.colors.accent
            )
        }
    }
}

@Composable
private fun ActivityItem(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

// ─── NutriScore Card ─────────────────────────────────────────

@Composable
private fun NutriScoreCard(distribution: Map<String, Int>, total: Int) {
    val grades = listOf("A", "B", "C", "D", "E")
    val gradeColors = mapOf(
        "A" to Color(0xFF1B8A2D),
        "B" to Color(0xFF7AC142),
        "C" to Color(0xFFFBBF24),
        "D" to Color(0xFFFF8C00),
        "E" to Color(0xFFE63312)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.stats_nutriscore),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(Modifier.height(12.dp))

        grades.forEach { grade ->
            val count = distribution[grade] ?: 0
            val fraction = if (total > 0) count.toFloat() / total else 0f

            val animatedFraction by animateFloatAsState(
                targetValue = fraction,
                animationSpec = tween(600),
                label = "nutriscore_$grade"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Grade label
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(gradeColors[grade] ?: Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = grade,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(CustomFrontendTheme.colors.borderColor.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(gradeColors[grade] ?: Color.Gray)
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Count
                Text(
                    text = count.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = CustomFrontendTheme.colors.defaultText,
                    modifier = Modifier.width(24.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────

private fun formatDecimal(value: String?): String {
    if (value == null) return "0"
    return try {
        BigDecimal(value).setScale(0, RoundingMode.HALF_UP).toString()
    } catch (_: Exception) {
        value
    }
}
