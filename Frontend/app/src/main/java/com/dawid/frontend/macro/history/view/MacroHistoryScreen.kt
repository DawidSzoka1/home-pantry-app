package com.dawid.frontend.macro.history.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.dawid.frontend.R
import com.dawid.frontend.global.calendar.CalendarRangePicker
import com.dawid.frontend.global.calendar.TimeFormat
import com.dawid.frontend.global.views.list.ProductImage
import com.dawid.frontend.macro.history.controller.ConsumedProductSummary
import com.dawid.frontend.macro.history.controller.MacroHistoryViewModel


@Composable
fun MacroHistoryScreen(viewModel: MacroHistoryViewModel, navController: NavController) {
    val uiState by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadData()
    }

    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background)
                    .verticalScroll(rememberScrollState())
            ) {
                // Date range selector
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .background(
                                CustomFrontendTheme.colors.background,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(R.string.start_date),
                            fontSize = 12.sp,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                        Text(
                            uiState.start.format(TimeFormat.fullDateFormat),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                    }

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent
                    )

                    Column(
                        Modifier
                            .weight(1f)
                            .background(
                                CustomFrontendTheme.colors.background,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(R.string.end_date),
                            fontSize = 12.sp,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                        Text(
                            uiState.end.format(TimeFormat.fullDateFormat),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                    }

                    IconButton(
                        onClick = { viewModel.onToggleCalendar(true) },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .background(
                                CustomFrontendTheme.colors.accent.copy(alpha = 0.2f),
                                RoundedCornerShape(10.dp)
                            )
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.accent
                        )
                    }
                }

                // Calendar dialog
                if (uiState.showCalendarDialog) {
                    var tempStart by remember { mutableStateOf(uiState.start) }
                    var tempEnd by remember { mutableStateOf(uiState.end) }
                    AlertDialog(
                        onDismissRequest = { viewModel.onToggleCalendar(false) },
                        title = {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = stringResource(R.string.select_date_range),
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = tempStart.toString(),
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = " - ",
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                    Text(
                                        text = tempEnd.toString(),
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        },
                        containerColor = CustomFrontendTheme.colors.itemCard,
                        text = {
                            CalendarRangePicker(
                                initialStart = tempStart,
                                initialEnd = tempEnd,
                                onTempRangeSelected = { s, e ->
                                    tempStart = s
                                    tempEnd = e
                                },
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.onDateRangeSelected(
                                    start = tempStart,
                                    end = tempEnd
                                )
                            }) {
                                Text(
                                    stringResource(R.string.ok),
                                    color = CustomFrontendTheme.colors.accent
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                viewModel.onToggleCalendar(false)
                            }) {
                                Text(
                                    stringResource(R.string.cancel),
                                    color = CustomFrontendTheme.colors.accent
                                )
                            }
                        }
                    )
                }

                // Loading state
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                    }
                } else if (uiState.fullDayLogs.isEmpty()) {
                    // Empty state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.no_history_data),
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    // Main chart card
                    Column(
                        Modifier
                            .padding(horizontal = 16.dp)
                            .background(Color.Transparent)
                            .border(
                                1.dp,
                                CustomFrontendTheme.colors.itemCard,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        // Header row
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    stringResource(R.string.period_summary),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CustomFrontendTheme.colors.defaultText
                                )
                                Text(
                                    "${uiState.start.format(TimeFormat.dayMonthFormat)} - ${
                                        uiState.end.format(TimeFormat.dayMonthFormat)
                                    }",
                                    fontSize = 14.sp,
                                    color = CustomFrontendTheme.colors.textSecondary
                                )
                            }

                            // List/Chart toggle
                            Row(
                                Modifier
                                    .background(
                                        CustomFrontendTheme.colors.itemCard,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.List,
                                    contentDescription = "List view",
                                    tint = if (uiState.selectedTab == "list") CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            if (uiState.selectedTab == "list") CustomFrontendTheme.colors.accent.copy(
                                                alpha = 0.3f
                                            ) else Color.Transparent,
                                            RoundedCornerShape(100)
                                        )
                                        .clickable { viewModel.selectTab("list") }
                                        .padding(4.dp)
                                )

                                Spacer(Modifier.width(8.dp))

                                Icon(
                                    Icons.Default.BarChart,
                                    contentDescription = "Chart view",
                                    tint = if (uiState.selectedTab == "chart") CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            if (uiState.selectedTab == "chart") CustomFrontendTheme.colors.accent.copy(
                                                alpha = 0.3f
                                            ) else Color.Transparent,
                                            RoundedCornerShape(100)
                                        )
                                        .clickable { viewModel.selectTab("chart") }
                                        .padding(4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        when (uiState.selectedTab) {
                            "list" -> ListChart(
                                avgCalories = uiState.avgCalories,
                                goalPercent = uiState.goalAchievementPercent,
                                avgProtein = uiState.avgProtein,
                                avgFats = uiState.avgFats,
                                avgCarbs = uiState.avgCarbs,
                                proteinGoal = uiState.goals?.proteinGoal ?: 0,
                                fatGoal = uiState.goals?.fatGoal ?: 0,
                                carbGoal = uiState.goals?.carbohydrateGoal ?: 0
                            )

                            "chart" -> {
                                if (uiState.proteinData.size >= 2) {
                                    NutritionChart(
                                        proteinData = uiState.proteinData,
                                        fatData = uiState.fatData,
                                        carbsData = uiState.carbsData,
                                        startDate = uiState.start,
                                        endDate = uiState.end
                                    )
                                } else {
                                    Text(
                                        stringResource(R.string.no_history_data),
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // NutriScore average for period
                uiState.avgNutriscore?.let { grade ->
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        com.dawid.frontend.macro.daily.view.NutriScoreBadge(grade = grade)
                    }
                }

                // NOVA Group average for period
                uiState.avgNovaGroup?.let { nova ->
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        com.dawid.frontend.macro.daily.view.NovaGroupBadge(value = nova)
                    }
                }

                // Consumed products list
                if (uiState.consumedProducts.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    ConsumedProductsSection(products = uiState.consumedProducts)
                }

                // Error display
                uiState.error?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.macro_history_title),
                navController = navController
            )
        },
    )
}

@Composable
private fun ConsumedProductsSection(products: List<ConsumedProductSummary>) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .background(
                CustomFrontendTheme.colors.itemCard,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.eaten_products_recipes),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = CustomFrontendTheme.colors.defaultText
        )
        Spacer(Modifier.height(12.dp))

        products.forEach { product ->
            ConsumedProductRow(product)
            if (product != products.last()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = CustomFrontendTheme.colors.borderColor.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
private fun ConsumedProductRow(product: ConsumedProductSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductImage(
            imageUrl = product.imageUrl,
            size = 44.dp,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = product.productName,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
                text = "${product.totalCalories.toInt()} kcal",
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
        }

        if (product.count > 1) {
            Box(
                modifier = Modifier
                    .background(
                        CustomFrontendTheme.colors.accent.copy(alpha = 0.15f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "x${product.count}",
                    color = CustomFrontendTheme.colors.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
