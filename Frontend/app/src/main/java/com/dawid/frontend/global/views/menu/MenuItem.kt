package com.dawid.frontend.global.views.menu
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun MenuItem(icon: ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit = {}) {
    val bgColor = if (selected) CustomFrontendTheme.colors.accent.copy(alpha = 0.15f) else Color.Transparent
    val textColor = if (selected) CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.defaultText

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = CustomFrontendTheme.colors.accent)
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = textColor, fontWeight = FontWeight.SemiBold)
    }
}