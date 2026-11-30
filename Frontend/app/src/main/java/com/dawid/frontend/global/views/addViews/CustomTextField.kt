package com.dawid.frontend.global.views.addViews

import android.graphics.drawable.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun CustomTextField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions? = null,
    enabled: Boolean = true,
) {
    Column {
        Text(
            text = title,
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = { onValueChange(it) },
            placeholder = {
                Text(
                    placeholder,
                    color = CustomFrontendTheme.colors.textSecondary
                )
            },
            keyboardOptions = keyboardOptions ?: KeyboardOptions(),
            singleLine = singleLine,
            enabled = enabled,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CustomFrontendTheme.colors.itemCard,
                unfocusedContainerColor = CustomFrontendTheme.colors.itemCard,
                disabledContainerColor = CustomFrontendTheme.colors.itemCard,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = CustomFrontendTheme.colors.accent,
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                disabledTextColor = CustomFrontendTheme.colors.textSecondary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = modifier
                .fillMaxWidth(),
        )
    }
}