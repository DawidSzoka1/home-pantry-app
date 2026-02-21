package com.dawid.frontend.inventory.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.inventory.responseModel.InventoryLogResponse
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange

@Composable
fun InventoryLogCard(
    log: InventoryLogResponse,
    modifier: Modifier = Modifier,
) {
    val (icon, iconColor) = getChangeTypeIcon(log.changeType ?: "")
    val description = getLogDescription(log)
    val dateDisplay = formatLogDate(log.createdAt ?: "")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CustomFrontendTheme.colors.itemCard, shape = MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconColor.copy(alpha = 0.15f), shape = MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.product?.name ?: "",
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = description,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 2
            )

            if (log.quantityAfter != null) {
                Text(
                    text = stringResource(R.string.log_quantity_after, log.quantityAfter, log.unitOfMeasure ?: ""),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            } else if (log.changeType != "ADDED") {
                Text(
                    text = stringResource(R.string.log_item_depleted),
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (log.inventory != null) {
                    Text(
                        text = log.inventory.name ?: "",
                        color = CustomFrontendTheme.colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "  ·  ",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = dateDisplay,
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun getChangeTypeIcon(changeType: String): Pair<ImageVector, Color> = when (changeType) {
    "ADDED" -> Icons.Default.Add to SuccessGreen
    "REMOVED" -> Icons.Default.Delete to ErrorRed
    "INCREASED" -> Icons.AutoMirrored.Filled.TrendingUp to SuccessGreen
    "DECREASED" -> Icons.AutoMirrored.Filled.TrendingDown to WarningOrange
    "RECIPE_USED" -> Icons.Default.Restaurant to Color(0xFF2196F3)
    else -> Icons.Default.Add to Color.Gray
}

@Composable
private fun getLogDescription(log: InventoryLogResponse): String {
    val qty = log.quantityChange ?: ""
    val unit = log.unitOfMeasure ?: ""
    val product = log.product?.name ?: ""
    val inventory = log.inventory?.name ?: ""
    val recipe = log.recipe?.name ?: ""

    return when (log.changeType) {
        "ADDED" -> stringResource(R.string.log_added_desc, qty, unit, product, inventory)
        "REMOVED" -> stringResource(R.string.log_removed_desc, product, inventory)
        "INCREASED" -> stringResource(R.string.log_increased_desc, product, qty, unit)
        "DECREASED" -> stringResource(R.string.log_decreased_desc, qty, unit, product)
        "RECIPE_USED" -> stringResource(R.string.log_recipe_used_desc, qty, unit, product, recipe)
        else -> ""
    }
}

private fun formatLogDate(isoDate: String): String {
    return try {
        val datePart = isoDate.substring(0, 10)
        val timePart = isoDate.substring(11, 16)
        "$datePart $timePart"
    } catch (e: Exception) {
        isoDate
    }
}
