package com.dawid.frontend.index.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalPizza
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText

@Composable
fun MacroSection(
    isLoading: Boolean,
    hasGoals: Boolean,
    calorieGoal: Int,
    caloriesConsumed: Int,
    proteinGoal: Int,
    proteinConsumed: Int,
    fatGoal: Int,
    fatConsumed: Int,
    carbGoal: Int,
    carbConsumed: Int,
    onNavigateToMacro: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToMacro() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.macro_for_today),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent.copy(0.7f)
                )
            }

            Spacer(Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CustomFrontendTheme.colors.accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                !hasGoals -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(R.string.set_macro_goals),
                            color = CustomFrontendTheme.colors.textSecondary,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToMacro,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustomFrontendTheme.colors.accent
                            )
                        ) {
                            Text(
                                stringResource(R.string.set_or_edit_goals),
                                color = WhiteText
                            )
                        }
                    }
                }

                else -> {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MacroItem(
                            icon = Icons.Outlined.LocalFireDepartment,
                            label = stringResource(R.string.calories),
                            value = "$caloriesConsumed / $calorieGoal",
                            unit = "kcal",
                            progress = safeProgress(caloriesConsumed, calorieGoal),
                            color = Color(0xFFFF6B35)
                        )
                        MacroItem(
                            icon = Icons.Outlined.Egg,
                            label = stringResource(R.string.protein),
                            value = "${proteinConsumed}g / ${proteinGoal}g",
                            progress = safeProgress(proteinConsumed, proteinGoal),
                            color = Color(0xFF3B82F6)
                        )
                        MacroItem(
                            icon = Icons.Outlined.OilBarrel,
                            label = stringResource(R.string.fat),
                            value = "${fatConsumed}g / ${fatGoal}g",
                            progress = safeProgress(fatConsumed, fatGoal),
                            color = Color(0xFFFACC15)
                        )
                        MacroItem(
                            icon = Icons.Outlined.LocalPizza,
                            label = stringResource(R.string.carbohydrates),
                            value = "${carbConsumed}g / ${carbGoal}g",
                            progress = safeProgress(carbConsumed, carbGoal),
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }
        }
    }
}

private fun safeProgress(consumed: Int, goal: Int): Float {
    if (goal <= 0) return 0f
    return (consumed.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
}

@Composable
fun MacroItem(
    icon: ImageVector,
    label: String,
    value: String,
    progress: Float,
    color: Color,
    unit: String? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = color,
                strokeWidth = 4.dp,
                trackColor = CustomFrontendTheme.colors.defaultText.copy(0.2f),
                strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
            )
            Icon(
                icon,
                contentDescription = label,
                tint = CustomFrontendTheme.colors.defaultText,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Text(
            value,
            color = CustomFrontendTheme.colors.defaultText.copy(0.7f),
            fontSize = 10.sp
        )
    }
}
