package com.dawid.frontend.presentation.global

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R

@Composable
fun ScanProductButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        text = { Text(text = stringResource(R.string.scan)) },
        icon = { Icon(Icons.Default.CameraAlt, contentDescription = "") },
        onClick = onClick,
        modifier = modifier
    )
}