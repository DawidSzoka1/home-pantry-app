package com.dawid.frontend.inventoryItem.view

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.global.views.list.ProductImage
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun InventoryItemCard(
    inventoryItem: InventoryItem,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = true, onClick = { onClick(inventoryItem.id.toString()) })
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Product image
        ProductImage(
            imageUrl = inventoryItem.product?.imageUrl,
            size = 56.dp,
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(Modifier.width(12.dp))

        // Text content
        Column(Modifier.weight(1f)) {
            inventoryItem.product?.name?.let {
                Text(
                    text = it,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Quantity and unit info
            val quantityText = buildString {
                append("Ilość: ${inventoryItem.quantity}")
                inventoryItem.product?.quantity?.let {
                    if (it.isNotBlank()) append(" $it")
                }
            }

            Text(
                text = quantityText,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Expiration date if available
            inventoryItem.expirationDate?.let { date ->
                Text(
                    text = "Ważne do: $date",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.8f)
        )
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 8.dp),
        thickness = 1.dp,
        color = CustomFrontendTheme.colors.itemCard
    )
}
