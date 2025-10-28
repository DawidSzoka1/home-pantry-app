package com.dawid.frontend.macro.daily.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun DailyMacroGoalInput(label: String, value: Int, color: Color, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { it.toIntOrNull()?.let(onChange) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 14.sp),
            modifier = Modifier
                .padding(top = 4.dp)
                .width(90.dp)
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(8.dp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = CustomFrontendTheme.colors.accent
            )
        )
    }
}