package com.dawid.frontend.macro.daily.view

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.macro.daily.controller.DailyMacroViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText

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
                    .background(Color(0xFF000000))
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
                            color = gray, // szare tło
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
                            sweepAngle = 360f * (dailyMacroUiState.caloriesProgress.coerceIn(0f, 1f)),
                            useCenter = false,
                            style = Stroke(width = 20f, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${dailyMacroUiState.totalCalories}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text("/ ${dailyMacroUiState.calorieGoal} kcal", color = gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Kalorie dzienne",
                                color = Color(0xFF8A2BE2),
                                fontWeight = FontWeight.Medium
                            )
                            OutlinedTextField(
                                value = dailyMacroUiState.calorieGoal.toString(),
                                onValueChange = {
                                    it.toIntOrNull()?.let { v ->
                                        dailyMacroViewModel.updateState {
                                            copy(
                                                calorieGoal = v,
                                                caloriesProgress = totalCalories.toFloat() / v
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(color = CustomFrontendTheme.colors.defaultText),
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .fillMaxWidth()
                                    .background(
                                        CustomFrontendTheme.colors.itemCard,
                                        RoundedCornerShape(8.dp)
                                    )
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Ustaw dzienne cele",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = "Edytuj",
                                    tint = CustomFrontendTheme.colors.accent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DailyMacroGoalInput(
                                "Białko",
                                dailyMacroUiState.proteinGoal,
                                Color(0xFF3B82F6)
                            ) {
                                it.let { v ->
                                    dailyMacroViewModel.updateState {
                                        copy(proteinGoal = v)
                                    }
                                }
                            }
                            DailyMacroGoalInput(
                                "Tłuszcze",
                                dailyMacroUiState.fatGoal,
                                Color(0xFFFBBF24)
                            ) {
                                it.let { v ->
                                    dailyMacroViewModel.updateState {
                                        copy(fatGoal = v)
                                    }
                                }
                            }
                            DailyMacroGoalInput(
                                "Węgle",
                                dailyMacroUiState.carbGoal,
                                Color(0xFF10B981)
                            ) {
                                it.let { v ->
                                    dailyMacroViewModel.updateState {
                                        copy(carbGoal = v)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { /* TODO: save to backend */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustomFrontendTheme.colors.itemCard,
                                contentColor = WhiteText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save",
                                tint = CustomFrontendTheme.colors.accent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Zapisz cele",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                }
                Spacer(modifier = Modifier.height(24.dp))
                DailyMacroProgressCard(
                    name = "Białko",
                    color = Color(0xFF3B82F6),
                    current = dailyMacroUiState.proteinConsumed,
                    goal = dailyMacroUiState.proteinGoal
                )

                DailyMacroProgressCard(
                    name = "Tłuszcze",
                    color = Color(0xFFFBBF24),
                    current = dailyMacroUiState.fatConsumed,
                    goal = dailyMacroUiState.fatGoal
                )

                DailyMacroProgressCard(
                    name = "Węglowodany",
                    color = Color(0xFF10B981),
                    current = dailyMacroUiState.carbConsumed,
                    goal = dailyMacroUiState.carbGoal
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExpandableCard(
                    title = "Uzupełnij makro",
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
                    title = "Spożyte produkty i przepisy",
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
                Text("Dzienne makro", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Dzisiaj, 24 paź", fontSize = 12.sp, color = Color(0xFFA0A0A0))
            }
        },
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Prev", tint = Color.White)
            }
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Next", tint = Color.White)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Outlined.History, contentDescription = "History", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000))
    )
}


@Composable
fun ExpandableCard(
    title: String,
    items: List<Triple<String, String, ImageVector?>>,
    detailed: Boolean = false
) {
    var expanded by remember { mutableStateOf(title == "Uzupełnij makro") }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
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
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = Color.White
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
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFF2C2C2C))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(desc, color = Color(0xFFA0A0A0), fontSize = 12.sp)
                            }
                            if (detailed) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("B: 30g", color = Color(0xFF3B82F6), fontSize = 12.sp)
                                    Text("T: 20g", color = Color(0xFFFBBF24), fontSize = 12.sp)
                                    Text("W: 40g", color = Color(0xFF10B981), fontSize = 12.sp)
                                }
                            } else if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color(0xFF8A2BE2)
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
