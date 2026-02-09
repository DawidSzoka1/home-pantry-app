package com.dawid.frontend.macro.history.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * List view showing averaged macro summary from API data.
 */
@Composable
fun ListChart(
    avgCalories: Int,
    goalPercent: Int,
    avgProtein: Int,
    avgFats: Int,
    avgCarbs: Int,
    proteinGoal: Int,
    fatGoal: Int,
    carbGoal: Int
) {
    // Two big summary cards
    Row(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        SummaryBigCard(
            stringResource(R.string.avg_daily_intake),
            stringResource(R.string.kcal_value, avgCalories),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        SummaryBigCard(
            stringResource(R.string.goal_achievement),
            stringResource(R.string.avg_percent, goalPercent),
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(16.dp))

    // Macro detail cards
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val proteinDiff = avgProtein - proteinGoal
        val proteinNote = when {
            proteinGoal == 0 -> "-"
            proteinDiff < 0 -> stringResource(R.string.below_goal, -proteinDiff)
            proteinDiff > 0 -> stringResource(R.string.above_goal, proteinDiff)
            else -> stringResource(R.string.goal_reached)
        }
        val proteinProgress = if (proteinGoal > 0) (avgProtein.toFloat() / proteinGoal).coerceAtMost(1f) else 0f

        MacroCard(
            stringResource(R.string.protein),
            stringResource(R.string.grams_value, avgProtein),
            proteinNote,
            Color(0xFFEF5350),
            proteinProgress,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))

        val fatDiff = avgFats - fatGoal
        val fatNote = when {
            fatGoal == 0 -> "-"
            fatDiff < 0 -> stringResource(R.string.below_goal, -fatDiff)
            fatDiff > 0 -> stringResource(R.string.above_goal, fatDiff)
            else -> stringResource(R.string.goal_reached)
        }
        val fatProgress = if (fatGoal > 0) (avgFats.toFloat() / fatGoal).coerceAtMost(1f) else 0f

        MacroCard(
            stringResource(R.string.fat),
            stringResource(R.string.grams_value, avgFats),
            fatNote,
            Color(0xFFFFB300),
            fatProgress,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))

        val carbDiff = avgCarbs - carbGoal
        val carbNote = when {
            carbGoal == 0 -> "-"
            carbDiff < 0 -> stringResource(R.string.below_goal, -carbDiff)
            carbDiff > 0 -> stringResource(R.string.above_goal, carbDiff)
            else -> stringResource(R.string.goal_reached)
        }
        val carbProgress = if (carbGoal > 0) (avgCarbs.toFloat() / carbGoal).coerceAtMost(1f) else 0f

        MacroCard(
            stringResource(R.string.carbohydrates),
            stringResource(R.string.grams_value, avgCarbs),
            carbNote,
            Color(0xFF53D22D),
            carbProgress,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SummaryBigCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(100.dp)
            .padding(end = 8.dp)
            .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(label, fontSize = 14.sp, color = CustomFrontendTheme.colors.textSecondary)
        Text(
            value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )
    }
}

@Composable
fun MacroCard(
    name: String,
    value: String,
    note: String,
    barColor: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name, fontSize = 12.sp, color = CustomFrontendTheme.colors.textSecondary)
        Text(
            value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Color(0x22000000), RoundedCornerShape(20.dp))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(barColor, RoundedCornerShape(20.dp))
            )
        }

        Text(note, fontSize = 12.sp, color = barColor)
    }
}
