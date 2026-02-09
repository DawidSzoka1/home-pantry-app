package com.dawid.frontend.macro.daily.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.daily.controller.DailyMacroState
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun DailyMacroProgressionSection(dailyMacroUiState: DailyMacroState) {

    DailyMacroProgressCard(
        name = stringResource(R.string.protein),
        color = Color(0xFF3B82F6),
        current = dailyMacroUiState.proteinConsumed,
        goal = dailyMacroUiState.proteinGoal
    )

    DailyMacroProgressCard(
        name = stringResource(R.string.fat),
        color = Color(0xFFFBBF24),
        current = dailyMacroUiState.fatConsumed,
        goal = dailyMacroUiState.fatGoal
    )

    DailyMacroProgressCard(
        name = stringResource(R.string.carbohydrates),
        color = Color(0xFF10B981),
        current = dailyMacroUiState.carbConsumed,
        goal = dailyMacroUiState.carbGoal
    )
}

@Composable
fun DailyMacroProgressCard(name: String, color: Color, current: Int, goal: Int) {
    val progress = if (goal > 0) (current.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val remaining = (goal - current).coerceAtLeast(0)
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(name, color = color, fontWeight = FontWeight.Medium)
                Text("$current g / $goal g", color = CustomFrontendTheme.colors.defaultText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = color,
                trackColor = Color(0xFF2C2C2C),
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                stringResource(R.string.remaining, remaining),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}
