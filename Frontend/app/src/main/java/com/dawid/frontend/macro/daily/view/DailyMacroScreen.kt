package com.dawid.frontend.macro.daily.view

import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.macro.daily.controller.DailyMacroViewModel
import com.dawid.frontend.ui.theme.BlueAccent
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.PurpleAccent
import com.dawid.frontend.ui.theme.TealAccent
import com.dawid.frontend.ui.theme.YellowAccent
import com.dawid.frontend.R

@Composable
fun DailyMacroScreen(dailyMacroViewModel: DailyMacroViewModel, navController: NavController) {
    val scroll = rememberScrollState()
    val dailyMacroUiState by dailyMacroViewModel.dailyMacroState.collectAsState()
    val accent = CustomFrontendTheme.colors.accent
    val gray = CustomFrontendTheme.colors.textSecondary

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
                            sweepAngle = 360f * (dailyMacroUiState.caloriesProgress.coerceIn(
                                0f,
                                1f
                            )),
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
                        Text("/ ${dailyMacroUiState.calorieGoal} kcal", color = gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                DailyMacroSetGoalsSection(dailyMacroUiState, dailyMacroViewModel)
                Spacer(modifier = Modifier.height(24.dp))
                DailyMacroProgressionSection(dailyMacroUiState)
                Spacer(modifier = Modifier.height(16.dp))

                ExpandableCard(
                    title = stringResource(R.string.complete_macro),
                    items = listOf(
                        Triple("Szejk białkowy", "~25g białka", Icons.Outlined.AddCircle),
                        Triple(
                            "Orzechy nerkowca (garść)",
                            "~15g tłuszczów",
                            Icons.Outlined.AddCircle
                        ),
                        Triple("Banan", "~25g węglowodanów", Icons.Outlined.AddCircle)
                    )
                )

                ExpandableCard(
                    title = stringResource(R.string.eaten_products_recipes),
                    items = listOf(
                        Triple("Omlet z warzywami", "450 kcal", null),
                        Triple("Pierś z kurczaka z ryżem", "600 kcal", null),
                        Triple("Jogurt naturalny z owocami", "300 kcal", null),
                        Triple("Sałatka grecka", "500 kcal", null)
                    ),
                    detailed = true
                )

                Spacer(modifier = Modifier.height(64.dp))
            }
        },
        topBar = {
            DailyMacroTopBar()
        },
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyMacroTopBar() {
    TopAppBar(
        title = {
            Column {
                Text(
                    stringResource(R.string.daily_macro),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.today_date, "24 Oct"),
                    fontSize = 12.sp,
                    color = CustomFrontendTheme.colors.textSecondary
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(
                    Icons.Outlined.ChevronLeft,
                    contentDescription = stringResource(R.string.previous),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = stringResource(R.string.next),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
            IconButton(onClick = { }) {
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


@Composable
fun ExpandableCard(
    title: String,
    items: List<Triple<String, String, ImageVector?>>,
    detailed: Boolean = false
) {
    val completeMacro = stringResource(R.string.complete_macro)
    var expanded by remember { mutableStateOf(title == completeMacro) }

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
                Text(
                    title,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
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
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    items.forEachIndexed { index, (name, desc, icon) ->
                        if (index > 0) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = CustomFrontendTheme.colors.defaultText
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    name,
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    desc,
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            if (detailed) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("B: 30g", color = BlueAccent, fontSize = 12.sp)
                                    Text("T: 20g", color = YellowAccent, fontSize = 12.sp)
                                    Text("W: 40g", color = TealAccent, fontSize = 12.sp)
                                }
                            } else if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = PurpleAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}
