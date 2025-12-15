package com.dawid.frontend.global.views.form

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    errorMessage: String? = null, // Jeśli nie null, pole świeci na czerwono
    isError: Boolean = errorMessage != null,
    modifier: Modifier = Modifier,
    minHeight: Int = 56,
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        // 1. Etykieta (Label)
        Text(
            text = label,
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(8.dp))

        // 2. Właściwe pole tekstowe
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.4f)
                )
            },
            isError = isError,
            singleLine = singleLine,
            trailingIcon = if (isError) {
                { Icon(Icons.Default.Error, contentDescription = "Błąd", tint = MaterialTheme.colorScheme.error) }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.2f),
                focusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.05f),
                unfocusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.05f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorCursorColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight.dp)
        )

        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}