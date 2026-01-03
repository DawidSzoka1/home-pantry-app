package com.dawid.frontend.global.views.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Image types for different entities with appropriate fallback icons.
 */
enum class ImageType(val icon: ImageVector) {
    PRODUCT(Icons.Default.Fastfood),
    RECIPE(Icons.AutoMirrored.Filled.MenuBook),
    INVENTORY_ITEM(Icons.Default.Inventory2),
    GENERIC(Icons.Default.Image)
}

/**
 * Reusable image component with loading state and fallback icon.
 *
 * @param imageUrl URL of the image to load (can be null)
 * @param contentDescription Accessibility description
 * @param modifier Modifier for the container
 * @param size Size of the image
 * @param shape Shape of the image (default: RoundedCornerShape)
 * @param imageType Type of image for appropriate fallback icon
 * @param backgroundColor Background color when showing fallback
 * @param iconTint Tint color for fallback icon
 */
@Composable
fun ImageWithFallback(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    shape: Shape = RoundedCornerShape(12.dp),
    imageType: ImageType = ImageType.GENERIC,
    backgroundColor: Color = CustomFrontendTheme.colors.accent.copy(alpha = 0.1f),
    iconTint: Color = CustomFrontendTheme.colors.accent
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNullOrBlank()) {
            // No image - show fallback icon
            Icon(
                imageVector = imageType.icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(size * 0.5f)
            )
        } else {
            // Load image with Coil
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(size * 0.3f),
                            strokeWidth = 2.dp,
                            color = iconTint
                        )
                    }
                },
                error = {
                    // Error loading image - show error icon
                    Icon(
                        imageVector = imageType.icon,
                        contentDescription = "Failed to load image",
                        tint = iconTint.copy(alpha = 0.5f),
                        modifier = Modifier.size(size * 0.5f)
                    )
                }
            )
        }
    }
}

/**
 * Circular image with fallback - useful for profile pics or small thumbnails.
 */
@Composable
fun CircularImageWithFallback(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    imageType: ImageType = ImageType.GENERIC,
    backgroundColor: Color = CustomFrontendTheme.colors.accent.copy(alpha = 0.1f),
    iconTint: Color = CustomFrontendTheme.colors.accent
) {
    ImageWithFallback(
        imageUrl = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        shape = CircleShape,
        imageType = imageType,
        backgroundColor = backgroundColor,
        iconTint = iconTint
    )
}

/**
 * Product image with appropriate fallback.
 */
@Composable
fun ProductImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    ImageWithFallback(
        imageUrl = imageUrl,
        contentDescription = "Product image",
        modifier = modifier,
        size = size,
        shape = shape,
        imageType = ImageType.PRODUCT
    )
}

/**
 * Recipe image with appropriate fallback.
 */
@Composable
fun RecipeImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    ImageWithFallback(
        imageUrl = imageUrl,
        contentDescription = "Recipe image",
        modifier = modifier,
        size = size,
        shape = shape,
        imageType = ImageType.RECIPE
    )
}

/**
 * Large card image for detail screens or large cards.
 */
@Composable
fun LargeCardImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    imageType: ImageType = ImageType.GENERIC
) {
    ImageWithFallback(
        imageUrl = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        size = 120.dp,
        shape = RoundedCornerShape(16.dp),
        imageType = imageType
    )
}
