package com.dawid.frontend.macro.history.view

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.threeten.bp.LocalDate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import org.threeten.bp.format.TextStyle
import org.threeten.bp.temporal.ChronoUnit
import kotlin.math.ceil


@Composable
fun NutritionChart(
    modifier: Modifier = Modifier,
    proteinData: List<Float>,
    fatData: List<Float>,
    carbsData: List<Float>,
    startDate: LocalDate,
    endDate: LocalDate
) {
    val locale = java.util.Locale.getDefault()
    val between = ChronoUnit.DAYS.between(startDate, endDate)
    val gray = CustomFrontendTheme.colors.textSecondary.toArgb()
    val accent = CustomFrontendTheme.colors.accent
    val lineColor = CustomFrontendTheme.colors.defaultText

    // Dynamic Y-axis: find max value across all datasets
    val allValues = proteinData + fatData + carbsData
    val maxValue = allValues.maxOrNull() ?: 100f
    // Round up to nearest nice step
    val yStep = when {
        maxValue <= 50f -> 10f
        maxValue <= 150f -> 25f
        maxValue <= 300f -> 50f
        maxValue <= 600f -> 100f
        else -> 200f
    }
    val yStepCount = ceil(maxValue / yStep).toInt().coerceAtLeast(2)
    val maxY = yStepCount * yStep

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val chartWidth = size.width
            val chartHeight = size.height
            val marginLeft = 50f
            val marginRight = 20f
            val marginBottom = 30f
            val marginTop = 10f

            // Horizontal grid lines and Y labels
            val yIntervals = (0..yStepCount).map { it * yStep }
            for (y in yIntervals) {
                val yPos =
                    chartHeight - marginBottom - ((y / maxY) * (chartHeight - marginBottom - marginTop))
                drawLine(
                    color = lineColor.copy(alpha = 0.3f),
                    start = Offset(marginLeft, yPos),
                    end = Offset(chartWidth - marginRight, yPos),
                    strokeWidth = 2f
                )
                drawContext.canvas.nativeCanvas.apply {
                    drawText(
                        y.toInt().toString(),
                        -10f,
                        yPos + 4f,
                        android.graphics.Paint().apply {
                            color = gray
                            textSize = 34f
                        }
                    )
                }
            }

            fun drawPolyline(data: List<Float>, color: Color) {
                if (data.size < 2) return
                val step = (chartWidth - marginLeft - marginRight) / (data.size - 1)
                val points = data.mapIndexed { index, value ->
                    val clampedValue = value.coerceIn(0f, maxY)
                    Offset(
                        marginLeft + index * step,
                        chartHeight - marginBottom - ((clampedValue / maxY) * (chartHeight - marginBottom - marginTop))
                    )
                }
                for (i in 0 until points.size - 1) {
                    drawLine(
                        color = color,
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 10f
                    )
                }
            }

            drawPolyline(proteinData, Color(0xFFEF5350)) // Red
            drawPolyline(fatData, Color(0xFFFFC107)) // Amber
            drawPolyline(carbsData, accent) // Blue

            // X labels (first, middle, last)
            if (between >= 2) {
                val xLabels = listOf(0L, between / 2, between)
                val dataPoints = (proteinData.size - 1).coerceAtLeast(1)
                xLabels.forEach { i ->
                    val x = marginLeft + (i.coerceAtMost(between - 1)) *
                            (chartWidth - marginLeft - marginRight) / dataPoints
                    val date = startDate.plusDays(i)
                    val monthStr = date.month.getDisplayName(TextStyle.SHORT, locale)
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            "${date.dayOfMonth} $monthStr",
                            x,
                            chartHeight - marginBottom + 60f,
                            android.graphics.Paint().apply {
                                color = gray
                                textSize = 34f
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                        )
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color(0xFFEF5350), RoundedCornerShape(2.dp))
            )
            Text(stringResource(R.string.protein), fontSize = 12.sp, color = CustomFrontendTheme.colors.defaultText)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color(0xFFFFC107), RoundedCornerShape(2.dp))
            )
            Text(stringResource(R.string.fat), fontSize = 12.sp, color = CustomFrontendTheme.colors.defaultText)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accent, RoundedCornerShape(2.dp))
            )
            Text(
                stringResource(R.string.carbohydrates),
                fontSize = 12.sp,
                color = CustomFrontendTheme.colors.defaultText
            )
        }
    }
}
