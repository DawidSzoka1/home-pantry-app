package com.dawid.frontend.global.views.genericTextFields

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dawid.frontend.global.views.errorMessages.ErrorMessageRow
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed


@Composable
fun OutlinedPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isVisible: Boolean,
    onVisibilityChange: () -> Unit,
    placeholder: String,
    strengthPair: Pair<Float, Color>? = null,
    isError:  Boolean = false,
    errorMessage: String? = null
) {
    Column {
        Text(label, color = CustomFrontendTheme.colors.defaultText, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null, tint = CustomFrontendTheme.colors.accent)
            },
            trailingIcon = {
                IconButton(onClick = onVisibilityChange) {
                    Icon(
                        imageVector = if (isVisible)
                            Icons.Default.Visibility
                        else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent
                    )
                }
            },
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            placeholder = { Text(placeholder) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) ErrorRed else CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = if (isError) ErrorRed else CustomFrontendTheme.colors.borderColor,
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                cursorColor = if (isError) ErrorRed else CustomFrontendTheme.colors.accent
            )
        )
        strengthPair?.let { (strength, color) ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CustomFrontendTheme.colors.borderColor.copy(alpha = 0.5f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction = strength)
                        .fillMaxHeight()
                        .background(color, RoundedCornerShape(50))
                )
            }
        }
        if (isError) {
            ErrorMessageRow(message = errorMessage)
        }
    }
    Spacer(Modifier.height(8.dp))
}