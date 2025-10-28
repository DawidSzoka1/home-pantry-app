package com.dawid.frontend.index.view

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.LocalPizza
import androidx.compose.material.icons.outlined.OilBarrel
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun MacroSection(){
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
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

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroItem(
                    icon = Icons.Outlined.Egg,
                    label = stringResource(R.string.protein),
                    value = "80g / 100g",
                    progress = 0.8f,
                    color = Color(0xFF3B82F6)
                )
                MacroItem(
                    icon = Icons.Outlined.OilBarrel,
                    label = stringResource(R.string.fat),
                    value = "50g / 70g",
                    progress = 0.71f,
                    color = Color(0xFFFACC15)
                )
                MacroItem(
                    icon = Icons.Outlined.LocalPizza,
                    label = stringResource(R.string.carbohydrates),
                    value = "200g / 250g",
                    progress = 0.8f,
                    color = Color(0xFFEF4444)
                )
            }
        }
    }
}

@Composable
fun MacroItem(icon: ImageVector, label: String, value: String, progress: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(64.dp)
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
            Icon(icon, contentDescription = label, tint = CustomFrontendTheme.colors.defaultText)
        }
        Text(label, color = CustomFrontendTheme.colors.defaultText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(value, color = CustomFrontendTheme.colors.defaultText.copy(0.7f), fontSize = 12.sp)
    }
}
