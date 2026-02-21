package com.dawid.frontend.macro.daily.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.macro.daily.controller.DailyMacroState
import com.dawid.frontend.macro.daily.controller.DailyMacroViewModel
import com.dawid.frontend.macro.DailyLog
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R
import com.dawid.frontend.global.calendar.TimeFormat
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneOffset

@Composable
fun DailyMacroScreen(dailyMacroViewModel: DailyMacroViewModel, navController: NavController) {
    val scroll = rememberScrollState()
    val dailyMacroUiState by dailyMacroViewModel.dailyMacroState.collectAsState()
    val accent = CustomFrontendTheme.colors.accent
    val gray = CustomFrontendTheme.colors.textSecondary
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        dailyMacroViewModel.getString = { context.getString(it) }
        dailyMacroViewModel.loadData()
    }

    // Refresh when returning from AddMeal screen
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("meal_added", false)?.collect { added ->
            if (added) {
                dailyMacroViewModel.forceRefresh()
                savedStateHandle["meal_added"] = false
            }
        }
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = "",
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .background(CustomFrontendTheme.colors.background)
                    .padding(16.dp)
            ) {
                if (dailyMacroUiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = accent)
                    }
                } else {
                    // Selected date chip
                    val fullDate = dailyMacroUiState.currentDate.format(TimeFormat.fullDateFormat)
                    val dateLabel = if (dailyMacroUiState.isToday)
                        stringResource(R.string.today_date, fullDate)
                    else
                        fullDate
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(
                                color = CustomFrontendTheme.colors.itemCard,
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = dateLabel,
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Circular calories progress
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawArc(
                                color = gray,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 20f, cap = StrokeCap.Round)
                            )
                        }
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawArc(
                                color = accent,
                                startAngle = -90f,
                                sweepAngle = 360f * dailyMacroUiState.caloriesProgress,
                                useCenter = false,
                                style = Stroke(width = 20f, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${dailyMacroUiState.totalCalories}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = CustomFrontendTheme.colors.defaultText
                            )
                            Text(
                                "/ ${dailyMacroUiState.calorieGoal} kcal",
                                color = gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    DailyMacroProgressionSection(dailyMacroUiState)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Eaten meals grouped by meal type
                    if (dailyMacroUiState.dailyLogs.isNotEmpty()) {
                        Text(
                            stringResource(R.string.eaten_products_recipes),
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        dailyMacroUiState.logsByMealType.forEach { (mealType, logs) ->
                            MealTypeSection(
                                mealType = mealType,
                                logs = logs,
                                onDeleteLog = { dailyMacroViewModel.deleteDailyLog(it) }
                            )
                        }
                    }

                    // Error display
                    dailyMacroUiState.error?.let { error ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))
            }
        },
        topBar = {
            DailyMacroTopBar(
                dailyMacroUiState = dailyMacroUiState,
                onPreviousDay = { dailyMacroViewModel.goToPreviousDay() },
                onNextDay = { dailyMacroViewModel.goToNextDay() },
                onDateSelected = { dailyMacroViewModel.goToDate(it) },
                onHistoryClick = { navController.navigate(Screen.MacroHistory.route) },
                onAddMealClick = { navController.navigate(Screen.AddMeal.route) },
                onGoalsClick = { navController.navigate(Screen.MacroGoals.route) }
            )
        },
    )
}

@Composable
fun MealTypeSection(
    mealType: MealType,
    logs: List<DailyLog>,
    onDeleteLog: (Int) -> Unit
) {
    val mealLabel = when (mealType) {
        MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
        MealType.LUNCH -> stringResource(R.string.meal_lunch)
        MealType.DINNER -> stringResource(R.string.meal_dinner)
        MealType.SNACK -> stringResource(R.string.meal_snack)
    }
    val mealIcon = when (mealType) {
        MealType.BREAKFAST -> Icons.Outlined.FreeBreakfast
        MealType.LUNCH -> Icons.Outlined.LunchDining
        MealType.DINNER -> Icons.Outlined.DinnerDining
        MealType.SNACK -> Icons.Outlined.Icecream
    }

    var expanded by remember { mutableStateOf(true) }

    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        mealIcon,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        mealLabel,
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "(${logs.size})",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    logs.forEachIndexed { index, log ->
                        if (index > 0) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f)
                            )
                        }
                        MealLogItem(log = log, onDelete = { log.id?.let(onDeleteLog) })
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun MealLogItem(log: DailyLog, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                log.productDetails?.name ?: stringResource(R.string.no_name),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                "${log.amountConsumed.toInt()}g · ${log.consumedCalories.toInt()} kcal",
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
            Row {
                Text(
                    "${stringResource(R.string.protein_label)}: ${log.consumedProtein.toInt()}g",
                    color = Color(0xFF3B82F6),
                    fontSize = 11.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "${stringResource(R.string.fats_label)}: ${log.consumedFat.toInt()}g",
                    color = Color(0xFFFBBF24),
                    fontSize = 11.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "${stringResource(R.string.carbs_label)}: ${log.consumedCarbohydrates.toInt()}g",
                    color = Color(0xFF10B981),
                    fontSize = 11.sp
                )
            }
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = Color(0xFFEF5350),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyMacroTopBar(
    dailyMacroUiState: DailyMacroState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onHistoryClick: () -> Unit,
    onAddMealClick: () -> Unit = {},
    onGoalsClick: () -> Unit = {}
) {
    val dateText = if (dailyMacroUiState.isToday) {
        stringResource(
            R.string.today_date,
            dailyMacroUiState.currentDate.format(TimeFormat.dayMonthFormat)
        )
    } else {
        dailyMacroUiState.currentDate.format(TimeFormat.fullDateFormat)
    }

    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMillis = dailyMacroUiState.currentDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val today = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                    return utcTimeMillis <= today
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selected = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(selected)
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    TopAppBar(
        title = {
            Column {
                Text(
                    stringResource(R.string.daily_macro),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    dateText,
                    fontSize = 12.sp,
                    color = CustomFrontendTheme.colors.textSecondary
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onPreviousDay) {
                Icon(
                    Icons.Outlined.ChevronLeft,
                    contentDescription = stringResource(R.string.previous),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
        },
        actions = {
            IconButton(
                onClick = onNextDay,
                enabled = !dailyMacroUiState.isToday
            ) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = stringResource(R.string.next),
                    tint = if (dailyMacroUiState.isToday)
                        CustomFrontendTheme.colors.textSecondary
                    else
                        CustomFrontendTheme.colors.defaultText
                )
            }
            IconButton(onClick = { showDatePicker = true }) {
                Icon(
                    Icons.Outlined.DateRange,
                    contentDescription = stringResource(R.string.select_date),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
            IconButton(onClick = onAddMealClick) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.add_meal),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
            IconButton(onClick = onGoalsClick) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.macro_goals_title),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
            IconButton(onClick = onHistoryClick) {
                Icon(
                    Icons.Outlined.History,
                    contentDescription = stringResource(R.string.history),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = CustomFrontendTheme.colors.itemCard)
    )
}
