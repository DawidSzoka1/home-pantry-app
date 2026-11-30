package com.dawid.frontend.scanner.view

import android.graphics.Rect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun AnimatedBoundingBox(
    boundingBox: Rect,
    previewWidth: Int,
    previewHeight: Int,
    imageWidth: Int,
    imageHeight: Int,
    enlarged: Boolean
) {
    val scaleX = previewWidth.toFloat() / imageWidth.toFloat()
    val scaleY = previewHeight.toFloat() / imageHeight.toFloat()

    val animatedScale by animateFloatAsState(
        targetValue = if (enlarged) 1.4f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = ""
    )

    val left = boundingBox.left * scaleX * animatedScale
    val top = boundingBox.top * scaleY * animatedScale
    val width = boundingBox.width() * scaleX * animatedScale
    val height = boundingBox.height() * scaleY * animatedScale

    Box(
        modifier = Modifier
            .absoluteOffset(left.dp, top.dp)
            .size(width.dp, height.dp)
            .border(4.dp, CustomFrontendTheme.colors.accent, RoundedCornerShape(8.dp))
    )
}
