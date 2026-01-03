package com.dawid.frontend.global.views.genericTextFields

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
import com.dawid.frontend.global.views.errorMessages.ErrorMessageRow
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed


@Composable
fun OutlinedTextFieldWithIcon(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
    spaceUp: Boolean = true
) {
    Column {
        if(!label.isEmpty()){
            Text(label, color = CustomFrontendTheme.colors.defaultText, fontWeight = FontWeight.Medium)
        }
        if(spaceUp) {
            Spacer(Modifier.height(4.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    icon, contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent
                )
            },
            trailingIcon = trailingIcon,
            placeholder = {
                Text(
                    placeholder,
                    color = CustomFrontendTheme.colors.borderColor
                )
            },
            singleLine = true,
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) ErrorRed else CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = if (isError) ErrorRed else CustomFrontendTheme.colors.borderColor,
                focusedTextColor = if (isError) ErrorRed else CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = if (isError) ErrorRed else CustomFrontendTheme.colors.defaultText
            )
        )
        if (isError) {
            ErrorMessageRow(message = errorMessage)
        }
    }
    Spacer(Modifier.height(8.dp))
}