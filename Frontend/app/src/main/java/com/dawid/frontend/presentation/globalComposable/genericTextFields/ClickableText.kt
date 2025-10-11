package com.dawid.frontend.presentation.globalComposable.genericTextFields

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration


@Composable
fun ClickableText(label: String, onClick: () -> Unit) {
    Text(
        text=label,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
            .clickable(enabled = true, onClick = onClick)

    )
}