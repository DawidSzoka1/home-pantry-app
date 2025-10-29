package com.dawid.frontend.global.views.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.WhiteText


@Composable
fun EmptyList(
    modifier: Modifier,
    title: String,
    description: String,
    buttonText: String,
    icon: ImageVector,
    onButtonClick: (() -> Unit)?
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmptyState(
            icon = icon,
            title = title,
            description = description,
            buttonText = buttonText,
            primaryColor = CustomFrontendTheme.colors.accent,
            textColor = CustomFrontendTheme.colors.defaultText,
            secondaryText = CustomFrontendTheme.colors.textSecondary,
            onClick = onButtonClick
        )
    }
}


@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    primaryColor: Color,
    textColor: Color,
    secondaryText: Color,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(primaryColor.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(48.dp)
            )
        }

        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Text(
            text = description,
            fontSize = 14.sp,
            color = secondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Button(
            onClick = { onClick?.invoke() },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            modifier = Modifier
                .height(48.dp)
                .shadow(6.dp, CircleShape)
        ) {
            Text(
                text = buttonText,
                color = WhiteText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}