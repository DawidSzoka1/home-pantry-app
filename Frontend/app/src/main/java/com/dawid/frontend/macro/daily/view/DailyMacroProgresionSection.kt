package com.dawid.frontend.macro.daily.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.daily.controller.DailyMacroState
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun DailyMacroProgressionSection(dailyMacroUiState: DailyMacroState) {
    var extendedExpanded by remember { mutableStateOf(false) }

    // Main macros row (Protein, Fat, Carbs) with circular progress
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MacroCircularItem(
                name = stringResource(R.string.protein),
                color = Color(0xFF3B82F6),
                current = dailyMacroUiState.proteinConsumed,
                goal = dailyMacroUiState.proteinGoal
            )
            MacroCircularItem(
                name = stringResource(R.string.fat),
                color = Color(0xFFFBBF24),
                current = dailyMacroUiState.fatConsumed,
                goal = dailyMacroUiState.fatGoal
            )
            MacroCircularItem(
                name = stringResource(R.string.carbohydrates),
                color = Color(0xFF10B981),
                current = dailyMacroUiState.carbConsumed,
                goal = dailyMacroUiState.carbGoal
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Extended nutrients - collapsible
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { extendedExpanded = !extendedExpanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.extended_nutrients_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Icon(
                    imageVector = if (extendedExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.textSecondary
                )
            }

            AnimatedVisibility(
                visible = extendedExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    CompactMacroProgressRow(
                        name = stringResource(R.string.sugar_label),
                        color = Color(0xFFE91E63),
                        current = dailyMacroUiState.sugarConsumed.toInt(),
                        goal = dailyMacroUiState.sugarGoal
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.saturated_fat_label),
                        color = Color(0xFFFF9800),
                        current = dailyMacroUiState.saturatedFatConsumed.toInt(),
                        goal = dailyMacroUiState.saturatedFatGoal
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.fiber_label),
                        color = Color(0xFF8BC34A),
                        current = dailyMacroUiState.fiberConsumed.toInt(),
                        goal = dailyMacroUiState.fiberGoal
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.salt_label),
                        color = Color(0xFF9E9E9E),
                        current = dailyMacroUiState.saltConsumed.toInt(),
                        goal = dailyMacroUiState.saltGoal
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.sodium_label),
                        color = Color(0xFF607D8B),
                        current = dailyMacroUiState.sodiumConsumed.toInt(),
                        goal = dailyMacroUiState.sodiumGoal,
                        unit = "mg"
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.caffeine_label),
                        color = Color(0xFF795548),
                        current = dailyMacroUiState.caffeineConsumed.toInt(),
                        goal = dailyMacroUiState.caffeineGoal,
                        unit = "mg"
                    )
                    CompactMacroProgressRow(
                        name = stringResource(R.string.cholesterol_label),
                        color = Color(0xFFFF5722),
                        current = dailyMacroUiState.cholesterolConsumed.toInt(),
                        goal = dailyMacroUiState.cholesterolGoal,
                        unit = "mg",
                        isLast = true
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // NutriScore badge
    dailyMacroUiState.avgNutriscore?.let { grade ->
        NutriScoreBadge(grade = grade)
        Spacer(modifier = Modifier.height(12.dp))
    }

    // NOVA Group badge
    dailyMacroUiState.avgNovaGroup?.let { nova ->
        NovaGroupBadge(value = nova)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun MacroCircularItem(
    name: String,
    color: Color,
    current: Int,
    goal: Int,
    size: Dp = 80.dp
) {
    val progress = if (goal > 0) (current.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val trackColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.25f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
            }
            Canvas(modifier = Modifier.matchParentSize()) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${current}g",
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                if (goal > 0) {
                    Text(
                        "/${goal}g",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            name,
            color = color,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CompactMacroProgressRow(
    name: String,
    color: Color,
    current: Int,
    goal: Int,
    unit: String = "g",
    isLast: Boolean = false
) {
    val progress = if (goal > 0) (current.toFloat() / goal).coerceIn(0f, 1f) else 0f

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                name,
                color = color,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
            if (goal > 0) {
                Text(
                    "$current / $goal $unit",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    "$current $unit",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
        if (goal > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = color,
                trackColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f),
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )
        }
        if (!isLast) Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun NutriScoreBadge(grade: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    stringResource(R.string.nutriscore_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    stringResource(R.string.nutriscore_avg_day),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf("A", "B", "C", "D", "E").forEach { letter ->
                    val letterColor = when (letter) {
                        "A" -> Color(0xFF1B7D3A)
                        "B" -> Color(0xFF85BB2F)
                        "C" -> Color(0xFFFECB02)
                        "D" -> Color(0xFFEE8100)
                        "E" -> Color(0xFFE63E11)
                        else -> Color.Gray
                    }
                    val isSelected = letter == grade.uppercase()
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 36.dp else 28.dp)
                            .background(
                                if (isSelected) letterColor else letterColor.copy(alpha = 0.2f),
                                RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            letter,
                            color = if (isSelected) Color.White else letterColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = if (isSelected) 16.sp else 12.sp
                        )
                    }
                    if (letter != "E") Spacer(Modifier.width(4.dp))
                }
            }
        }
    }
}

@Composable
fun NovaGroupBadge(value: Double) {
    val roundedValue = kotlin.math.round(value).toInt().coerceIn(1, 4)

    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    stringResource(R.string.nova_group_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    stringResource(R.string.nova_group_desc),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                (1..4).forEach { group ->
                    val groupColor = when (group) {
                        1 -> Color(0xFF1B7D3A)
                        2 -> Color(0xFF85BB2F)
                        3 -> Color(0xFFEE8100)
                        4 -> Color(0xFFE63E11)
                        else -> Color.Gray
                    }
                    val isSelected = group == roundedValue
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 36.dp else 28.dp)
                            .background(
                                if (isSelected) groupColor else groupColor.copy(alpha = 0.2f),
                                RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$group",
                            color = if (isSelected) Color.White else groupColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = if (isSelected) 16.sp else 12.sp
                        )
                    }
                    if (group != 4) Spacer(Modifier.width(4.dp))
                }
            }
        }
    }
}
