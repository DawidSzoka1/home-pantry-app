package com.dawid.frontend.presentation.settings.compose

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.LocalFrontendColors

@Composable
fun SectionHeader(title: String) {
    val colors = LocalFrontendColors.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        color=colors.defaultText,
        fontSize = 20.sp
    )
}