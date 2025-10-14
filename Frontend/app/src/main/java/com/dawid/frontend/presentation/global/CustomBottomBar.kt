package com.dawid.frontend.presentation.global

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomBottomBar(addTitle: String, addAction: () -> Unit, scanAction: () -> Unit) {
    BottomAppBar(
        actions = {
            ExtendedFloatingActionButton(
                text = { Text(addTitle) },
                icon = { Icon(Icons.Default.Add, contentDescription = "") },
                onClick = addAction,
                modifier = Modifier.padding(start = 8.dp)
            )
        },
        floatingActionButton = {
            ScanProductButton(
                onClick = scanAction,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    )
}