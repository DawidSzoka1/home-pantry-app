package com.dawid.frontend.global.views.screen

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun RowScope.BottomNavItem(
    label: String,
    icon: ImageVector,
    color: Color,
    isSelected: Boolean = false,
    selectedColor: Color,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = isSelected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) selectedColor else color.copy(alpha = 0.6f)
            )
        },
        label = {
            Text(
                label,
                color = if (isSelected) selectedColor else color.copy(alpha = 0.6f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = selectedColor,
            unselectedIconColor = color.copy(alpha = 0.6f),
            selectedTextColor = selectedColor,
            unselectedTextColor = color.copy(alpha = 0.6f),
            indicatorColor = selectedColor.copy(alpha = 0.1f)
        )
    )
}