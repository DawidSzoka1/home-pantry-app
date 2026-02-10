package com.dawid.frontend.support.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.dawid.frontend.support.service.Question
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange

/**
 * Card displaying a support question summary in a list.
 */
@Composable
fun QuestionCard(
    question: Question,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = question.message,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(status = question.status)
                TypeBadge(type = question.type)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatDate(question.createdAt),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

/**
 * Status badge with color coding.
 */
@Composable
fun StatusBadge(status: String) {
    val (label, color) = when (status) {
        "NEW" -> stringResource(R.string.support_status_new) to CustomFrontendTheme.colors.accent
        "IN_PROGRESS" -> stringResource(R.string.support_status_in_progress) to WarningOrange
        "REPLIED" -> stringResource(R.string.support_status_replied) to SuccessGreen
        "RESOLVED" -> stringResource(R.string.support_status_resolved) to SuccessGreen
        "CLOSED" -> stringResource(R.string.support_status_closed) to ErrorRed
        else -> status to CustomFrontendTheme.colors.textSecondary
    }

    Text(
        text = label,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(
                color.copy(alpha = 0.15f),
                RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

/**
 * Type badge showing question category.
 */
@Composable
fun TypeBadge(type: String) {
    val label = when (type) {
        "GEN" -> stringResource(R.string.support_type_general)
        "BUG" -> stringResource(R.string.support_type_bug)
        "FEA" -> stringResource(R.string.support_type_feature)
        "ACC" -> stringResource(R.string.support_type_account)
        "OTH" -> stringResource(R.string.support_type_other)
        else -> type
    }

    Text(
        text = label,
        color = CustomFrontendTheme.colors.textSecondary,
        fontSize = 11.sp,
        modifier = Modifier
            .background(
                CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.1f),
                RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

/**
 * Format ISO date string to a short display format.
 */
fun formatDate(isoDate: String?): String {
    if (isoDate == null) return ""
    return try {
        isoDate.substring(0, 10)
    } catch (e: Exception) {
        isoDate
    }
}
