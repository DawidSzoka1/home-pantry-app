package com.dawid.frontend.global.views.list


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun ImageIconSection(
    icon: ImageVector,
    image: String?,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    if (image != null) {
        AsyncImage(
            model = image,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = iconModifier
            )
        }
    }
}


@Composable
fun ImageItemCard(
    icon: ImageVector,
    image: String?,
    size: Int = 48,
    shape: Shape = CircleShape,
) {
    var modifier = Modifier
        .size(size.dp)
        .clip(shape)
    if (image == null) {
        modifier = modifier
            .background(CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f))
    }
    ImageIconSection(icon, image, modifier)
}
