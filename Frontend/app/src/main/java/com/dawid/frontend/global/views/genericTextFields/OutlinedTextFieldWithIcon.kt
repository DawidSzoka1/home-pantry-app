package com.dawid.frontend.global.views.genericTextFields

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.PasswordStrengthWeak


@Composable
fun OutlinedTextFieldWithIcon(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    errorMassage: String? = null,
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
                focusedBorderColor = if (isError) PasswordStrengthWeak else CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = if (isError) PasswordStrengthWeak else CustomFrontendTheme.colors.borderColor,
                focusedTextColor = if (isError) PasswordStrengthWeak else CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = if (isError) PasswordStrengthWeak else CustomFrontendTheme.colors.defaultText
            )
        )
        if (isError && !errorMassage.isNullOrEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = "Error",
                    tint = PasswordStrengthWeak,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = errorMassage,
                    color = PasswordStrengthWeak,
                    fontSize = 13.sp
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}