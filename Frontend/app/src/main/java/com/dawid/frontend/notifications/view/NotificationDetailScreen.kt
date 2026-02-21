package com.dawid.frontend.notifications.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.notifications.controller.NotificationsViewModel
import com.dawid.frontend.notifications.model.NotificationDto
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun NotificationDetailScreen(
    notificationId: Int,
    viewModel: NotificationsViewModel,
    navController: NavController
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(notificationId) {
        viewModel.getString = { context.getString(it) }
        viewModel.markRead(notificationId)
    }

    val notification = state.notifications.find { it.id == notificationId }

    BaseScreen(
        navController = navController,
        primaryScreenName = stringResource(R.string.notification_detail_title),
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.notification_detail_title)
            )
        },
        bottomBar = {},
        content = { modifier ->
            when {
                notification == null -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                    }
                }

                else -> {
                    NotificationDetailContent(
                        modifier = modifier,
                        notification = notification
                    )
                }
            }
        }
    )
}

@Composable
private fun NotificationDetailContent(
    modifier: Modifier,
    notification: NotificationDto
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Type badge row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NotificationTypeBadge(type = notification.notificationType)
            Spacer(Modifier.weight(1f))
            ReadStatusBadge(isRead = notification.isRead)
        }

        // Main content card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(16.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            notificationIconBg(notification.notificationType),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = notificationIcon(notification.notificationType),
                        contentDescription = null,
                        tint = notificationIconTint(notification.notificationType),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = notification.title,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)
            )

            // Message body
            Text(
                text = notification.message,
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }

        // Timestamps card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val displaySentAt = notification.sentAt ?: notification.createdAt
            TimestampRow(
                label = stringResource(R.string.notification_sent_at),
                timestamp = displaySentAt
            )
            notification.receivedAt?.let { receivedAt ->
                TimestampRow(
                    label = stringResource(R.string.notification_received_at),
                    timestamp = receivedAt
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun NotificationTypeBadge(type: String) {
    val (label, color) = when (type) {
        "l" -> Pair(stringResource(R.string.notification_type_low_stock), WarningOrange)
        "e" -> Pair(stringResource(R.string.notification_type_expiry), ErrorRed)
        "g" -> Pair(stringResource(R.string.notification_type_goal), SuccessGreen)
        "n" -> Pair(stringResource(R.string.notification_type_recipe), Color(0xFF6C63FF))
        else -> Pair(stringResource(R.string.notification_type_other), CustomFrontendTheme.colors.textSecondary)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ReadStatusBadge(isRead: Boolean) {
    val label = if (isRead) stringResource(R.string.notification_received)
    else stringResource(R.string.notification_unread)
    val color = if (isRead) SuccessGreen else CustomFrontendTheme.colors.accent

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun TimestampRow(label: String, timestamp: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 13.sp
        )
        Text(
            text = formatFullDateTime(timestamp),
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatFullDateTime(isoString: String): String {
    return try {
        val zdt = ZonedDateTime.parse(isoString).withZoneSameInstant(ZoneId.systemDefault())
        zdt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
    } catch (_: Exception) {
        isoString.take(16)
    }
}
