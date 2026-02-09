package com.dawid.frontend.index.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RamenDining
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.Screen
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.index.controller.IndexViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText
import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit


@Composable
fun IndexScreen(
    indexViewModel: IndexViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    val state by indexViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        indexViewModel.getString = { context.getString(it) }
        indexViewModel.loadData()
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.home),
        navController = navController,
        topTitle = "",
        topBar = {
            IndexTopBar { navController.navigate(Screen.Setting.route) }
        },
        content = { modifier ->
            Column(
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                MacroSection(
                    isLoading = state.isLoadingMacro,
                    hasGoals = state.hasGoals,
                    calorieGoal = state.calorieGoal,
                    caloriesConsumed = state.caloriesConsumed,
                    proteinGoal = state.proteinGoal,
                    proteinConsumed = state.proteinConsumed,
                    fatGoal = state.fatGoal,
                    fatConsumed = state.fatConsumed,
                    carbGoal = state.carbGoal,
                    carbConsumed = state.carbConsumed,
                    onNavigateToMacro = {
                        navController.navigate(Screen.DailyMacro.route)
                    }
                )

                Spacer(Modifier.height(16.dp))

                // Quick actions
                QuickActionsRow(
                    onScan = { navController.navigate(Screen.Scanner.route) },
                    onAddRecipe = { navController.navigate(Screen.RecipeAdd.route) },
                    onAddProduct = { navController.navigate(Screen.InventoryItemAdd.route) }
                )

                Spacer(Modifier.height(16.dp))

                // Expiring products card
                ExpiringProductsCard(
                    isLoading = state.isLoadingExpiring,
                    expiringItems = state.expiringItems,
                    expiringCount = state.expiringCount,
                    onScanClick = { navController.navigate(Screen.Scanner.route) },
                    onSeeAllClick = { navController.navigate(Screen.InventoryItem.route) }
                )

                Spacer(Modifier.height(24.dp))

                RecipesSection(
                    recipes = state.recommendations,
                    isLoading = state.isLoadingRecommendations,
                    navController = navController
                )
            }
        }
    )
}

@Composable
private fun QuickActionsRow(
    onScan: () -> Unit,
    onAddRecipe: () -> Unit,
    onAddProduct: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionButton(
            icon = Icons.Outlined.QrCodeScanner,
            label = stringResource(R.string.scan_product),
            onClick = onScan,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Outlined.RamenDining,
            label = stringResource(R.string.recipe_add),
            onClick = onAddRecipe,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Outlined.Add,
            label = stringResource(R.string.add_product),
            onClick = onAddProduct,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = CustomFrontendTheme.colors.accent
        )
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun ExpiringProductsCard(
    isLoading: Boolean,
    expiringItems: List<com.dawid.frontend.inventoryItem.controller.InventoryItem>,
    expiringCount: Int,
    onScanClick: () -> Unit,
    onSeeAllClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.stock_status),
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CustomFrontendTheme.colors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                expiringCount == 0 -> {
                    Text(
                        stringResource(R.string.no_expiring_products),
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                }

                else -> {
                    Text(
                        stringResource(R.string.products_expiring_soon, expiringCount),
                        color = CustomFrontendTheme.colors.defaultText.copy(0.7f),
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))

                    // Show up to 3 expiring items
                    expiringItems.take(3).forEach { item ->
                        val productName = item.product?.name ?: stringResource(R.string.no_name)
                        val expiryText = getExpiryText(item.expirationDate)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(
                                    CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                productName,
                                color = CustomFrontendTheme.colors.defaultText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                expiryText,
                                color = if (isExpiredOrToday(item.expirationDate))
                                    MaterialTheme.colorScheme.error
                                else
                                    CustomFrontendTheme.colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onScanClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CustomFrontendTheme.colors.accent
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.add_or_scan), color = WhiteText)
                }
                if (expiringCount > 3) {
                    OutlinedButton(
                        onClick = onSeeAllClick,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CustomFrontendTheme.colors.accent
                        )
                    ) {
                        Text(stringResource(R.string.see_all))
                    }
                }
            }
        }
    }
}

@Composable
private fun getExpiryText(expirationDate: String?): String {
    if (expirationDate == null) return ""

    val expiry = LocalDate.parse(expirationDate)
    val today = LocalDate.now()
    val days = ChronoUnit.DAYS.between(today, expiry).toInt()

    return  when {
        days < 0 -> stringResource(R.string.expired)
        days == 0 -> stringResource(R.string.expiring_today)
        days == 1 -> stringResource(R.string.expiring_tomorrow)
        else -> stringResource(R.string.expiring_in_days, days)
    }
}

private fun isExpiredOrToday(expirationDate: String?): Boolean {
    if (expirationDate == null) return false
    return try {
        val expiry = LocalDate.parse(expirationDate)
        !expiry.isAfter(LocalDate.now())
    } catch (_: Exception) {
        false
    }
}
