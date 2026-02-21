package com.dawid.frontend.inventoryItem.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.ProductImage
import com.dawid.frontend.inventoryItem.controller.ExpiryStatus
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.getExpiryStatus
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.WarningOrange
import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit

@Composable
fun InventoryItemCard(
    inventoryItem: InventoryItem,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit
) {
    val expiryStatus = getExpiryStatus(inventoryItem.expirationDate)
    val borderColor = when (expiryStatus) {
        ExpiryStatus.EXPIRED -> ErrorRed
        ExpiryStatus.EXPIRING_SOON -> WarningOrange
        ExpiryStatus.OK -> null
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (borderColor != null) {
                    Modifier.background(borderColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = true, onClick = { onClick((inventoryItem.product?.id ?: inventoryItem.id).toString()) })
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
                append("${stringResource(R.string.quantity)}: ${inventoryItem.quantity}")
                inventoryItem.unitOfMeasure?.let { append(" $it") }
                if (inventoryItem.instanceCount > 1) {
                    append(" (${inventoryItem.instanceCount} ${stringResource(R.string.instances_label)})")
                }
            }

            Text(
                text = quantityText,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Expiration date with status
            inventoryItem.expirationDate?.let { date ->
                val statusColor = when (expiryStatus) {
                    ExpiryStatus.EXPIRED -> ErrorRed
                    ExpiryStatus.EXPIRING_SOON -> WarningOrange
                    ExpiryStatus.OK -> CustomFrontendTheme.colors.textSecondary
                }

                val statusText = when (expiryStatus) {
                    ExpiryStatus.EXPIRED -> stringResource(R.string.expired)
                    ExpiryStatus.EXPIRING_SOON -> {
                        val daysUntil = try {
                            ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date))
                        } catch (e: Exception) { 0L }
                        when (daysUntil.toInt()) {
                            0 -> stringResource(R.string.expiring_today)
                            1 -> stringResource(R.string.expiring_tomorrow)
                            else -> stringResource(R.string.expiring_in_days, daysUntil.toInt())
                        }
                    }
                    ExpiryStatus.OK -> "${stringResource(R.string.expiry_date)}: $date"
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (expiryStatus != ExpiryStatus.OK) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = if (expiryStatus != ExpiryStatus.OK) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = borderColor?.copy(alpha = 0.8f) ?: CustomFrontendTheme.colors.accent.copy(alpha = 0.8f)
        )
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 8.dp),
        thickness = 1.dp,
        color = CustomFrontendTheme.colors.itemCard
    )
}
