package com.dawid.frontend.global.views.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Generic list item card component for consistent styling across lists.
 *
 * @param id Unique identifier for the item
 * @param title Primary text to display
 * @param subtitle Secondary text to display (optional)
 * @param icon Icon to display on the left side
 * @param imageUrl Optional image URL for the ImageItemCard
 * @param onClick Callback when the card is clicked
 * @param trailingContent Optional custom trailing content (default: chevron icon)
 * @param subtitleContent Optional composable for custom subtitle layout
 * @param showDivider Whether to show a divider below the card
 * @param modifier Additional modifier for the card
 */
@Composable
fun GenericListItemCard(
    id: String,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    imageUrl: String? = null,
    onClick: (String) -> Unit,
    trailingContent: @Composable (() -> Unit)? = {
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.8f)
        )
    },
    subtitleContent: @Composable (() -> Unit)? = null,
    showDivider: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = true) { onClick(id) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ImageItemCard(icon, imageUrl)

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitleContent != null) {
                subtitleContent()
            } else if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        trailingContent?.invoke()
    }

    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 8.dp),
            thickness = 2.dp,
            color = CustomFrontendTheme.colors.itemCard
        )
    }
}
