package com.dawid.frontend.presentation.index

import androidx.compose.ui.graphics.vector.ImageVector

data class HomeItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)
