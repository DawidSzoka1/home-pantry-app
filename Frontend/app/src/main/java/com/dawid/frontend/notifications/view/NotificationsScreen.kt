package com.dawid.frontend.notifications.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.notifications.controller.NotificationsViewModel
import com.dawid.frontend.notifications.model.NotificationDto
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    navController: NavController
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.load()
    }

    BaseScreen(
        navController = navController,
        primaryScreenName = stringResource(R.string.notifications),
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.notifications),
                actions = {
                    if (state.unreadCount > 0) {
                        IconButton(onClick = { viewModel.markAllRead() }) {
                            Icon(
                                Icons.Outlined.DoneAll,
                                contentDescription = stringResource(R.string.notifications_mark_all_read),
                                tint = CustomFrontendTheme.colors.accent
                            )
                        }
                    }
                }
            )
        },
        content = { modifier ->
            when {
                state.isLoading -> {
                    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                    }
                }

                state.notifications.isEmpty() -> {
                    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = CustomFrontendTheme.colors.textSecondary
                            )
                            Text(
                                stringResource(R.string.notifications_empty),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                stringResource(R.string.notifications_empty_hint),
                                color = CustomFrontendTheme.colors.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.notifications, key = { it.id }) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = {
                                    navController.navigate(
                                        Screen.NotificationDetail.route + "/${notification.id}"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun NotificationCard(
    notification: NotificationDto,
    onClick: () -> Unit
) {
    val isUnread = !notification.isRead
    val bgColor = if (isUnread)
        CustomFrontendTheme.colors.accent.copy(alpha = 0.06f)
    else
        Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Type icon
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(notificationIconBg(notification.notificationType)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = notificationIcon(notification.notificationType),
                contentDescription = null,
                tint = notificationIconTint(notification.notificationType),
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = notification.message,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatRelativeTime(notification.createdAt),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 11.sp
            )
        }

        // Unread dot
        if (isUnread) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(8.dp)
                    .background(CustomFrontendTheme.colors.accent, CircleShape)
            )
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.15f)
    )
}

internal fun notificationIcon(type: String): ImageVector = when (type) {
    "l" -> Icons.Default.Warehouse
    "e" -> Icons.Default.CalendarToday
    "g" -> Icons.Default.CheckCircle
    "n" -> Icons.Default.RestaurantMenu
    else -> Icons.Outlined.AutoAwesome
}

internal fun notificationIconTint(type: String): Color = when (type) {
    "l" -> WarningOrange
    "e" -> ErrorRed
    "g" -> SuccessGreen
    "n" -> Color(0xFF6C63FF)
    else -> Color(0xFF6C63FF)
}

@Composable
internal fun notificationIconBg(type: String): Color = when (type) {
    "l" -> WarningOrange.copy(alpha = 0.12f)
    "e" -> ErrorRed.copy(alpha = 0.12f)
    "g" -> SuccessGreen.copy(alpha = 0.12f)
    "n" -> Color(0xFF6C63FF).copy(alpha = 0.12f)
    else -> CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.1f)
}

internal fun formatRelativeTime(isoString: String): String {
    return try {
        val zdt = ZonedDateTime.parse(isoString).withZoneSameInstant(ZoneId.systemDefault())
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        val minutes = ChronoUnit.MINUTES.between(zdt, now)
        when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            minutes < 1440 -> "${minutes / 60}h ago"
            minutes < 2880 -> "Yesterday"
            else -> "${minutes / 1440}d ago"
        }
    } catch (_: Exception) {
        isoString.take(10)
    }
}
