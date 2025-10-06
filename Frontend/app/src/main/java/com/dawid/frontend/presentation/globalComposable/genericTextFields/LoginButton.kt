package com.dawid.frontend.presentation.globalComposable.genericTextFields

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable


@Composable
fun LoginButton(
    label: String = "Log in",
    onSubmit: () -> Unit
) {
    Button (
        onClick = onSubmit,
        content = { Text(text=label) }
    )
}
