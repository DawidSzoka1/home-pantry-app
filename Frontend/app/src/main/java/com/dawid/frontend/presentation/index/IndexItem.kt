package com.dawid.frontend.presentation.index

import androidx.compose.ui.graphics.vector.ImageVector

data class IndexItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val subtitle: String
)
