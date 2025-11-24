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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun ListChart() {

    // Two big cards
    Row(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        SummaryBigCard(
            "Średnie dzienne spożycie",
            "2150 kcal",
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        SummaryBigCard(
            "Osiągnięcie celów",
            "Średnio 95%",
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(16.dp))

    // Macros (3 columns)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MacroCard(
            "Białko",
            "125g",
            "-15g do celu",
            Color.Red,
            0.892f,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        MacroCard(
            "Tłuszcze",
            "65g",
            "+5g ponad cel",
            Color(0xFFFFB300),
            1f,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        MacroCard(
            "Węgle",
            "240g",
            "Cel osiągnięty",
            Color(0xFF53D22D),
            1f,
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