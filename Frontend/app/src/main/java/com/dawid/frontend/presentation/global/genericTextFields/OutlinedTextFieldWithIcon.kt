package com.dawid.frontend.presentation.global.genericTextFields

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun OutlinedTextFieldWithIcon(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector
) {
    Column {
        Text(label, color = CustomFrontendTheme.colors.defaultText, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    icon, contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent
                )
            },
            placeholder = {
                Text(
                    placeholder,
                    color = CustomFrontendTheme.colors.borderColor
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText
            )
        )
    }
    Spacer(Modifier.height(8.dp))
}