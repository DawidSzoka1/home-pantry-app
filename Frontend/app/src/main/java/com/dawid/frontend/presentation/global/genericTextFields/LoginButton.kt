package com.dawid.frontend.presentation.global.genericTextFields

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun LoginButton(
    label: String = "Log in",
    onSubmit: () -> Unit
) {
    Button (
        onClick = onSubmit,
        content = { Text(text=label) },
        modifier = Modifier
            .widthIn(max=200.dp)
            .fillMaxWidth()

    )
}
