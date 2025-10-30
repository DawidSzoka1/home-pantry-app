package com.dawid.frontend.notifications.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    navController: NavController
) {
    var lowStock by remember { mutableStateOf(true) }
    var expiryDate by remember { mutableStateOf(true) }
    var goalAchieved by remember { mutableStateOf(true) }
    var limitExceeded by remember { mutableStateOf(true) }
    var newRecipes by remember { mutableStateOf(true) }

    val sectionDivider = Color(0xFF2E4328)

    BaseScreen(
        navController = navController,
        primaryScreenName = stringResource(R.string.notifications),
        content = { modifier ->
            Column(modifier = modifier.fillMaxSize()) {
                NotificationSection(
                    title = "Magazyn",
                    items = listOf(
                        NotificationItem(
                            icon = Icons.Default.Warehouse,
                            label = "Niski stan magazynu",
                            checked = lowStock,
                            onCheckedChange = { lowStock = it }
                        ),
                        NotificationItem(
                            icon = Icons.Default.CalendarToday,
                            label = "Data ważności",
                            checked = expiryDate,
                            onCheckedChange = { expiryDate = it }
                        )
                    ),
                    dividerColor = CustomFrontendTheme.colors.itemCard,
                    trackColor = CustomFrontendTheme.colors.itemCard,
                    primaryColor = CustomFrontendTheme.colors.accent
                )

                NotificationSection(
                    title = "Cele Żywieniowe",
                    items = listOf(
                        NotificationItem(
                            icon = Icons.Default.CheckCircle,
                            label = "Osiągnięcie celu makro",
                            checked = goalAchieved,
                            onCheckedChange = { goalAchieved = it }
                        ),
                        NotificationItem(
                            icon = Icons.Default.Warning,
                            label = "Przekroczenie limitu",
                            checked = limitExceeded,
                            onCheckedChange = { limitExceeded = it }
                        )
                    ),
                    dividerColor = CustomFrontendTheme.colors.itemCard,
                    trackColor = CustomFrontendTheme.colors.itemCard,
                    primaryColor = CustomFrontendTheme.colors.accent
                )

                NotificationSection(
                    title = "Przepisy",
                    items = listOf(
                        NotificationItem(
                            icon = Icons.Default.RestaurantMenu,
                            label = "Nowe propozycje przepisów",
                            checked = newRecipes,
                            onCheckedChange = { newRecipes = it }
                        )
                    ),
                    dividerColor = CustomFrontendTheme.colors.itemCard,
                    trackColor = CustomFrontendTheme.colors.itemCard,
                    primaryColor = CustomFrontendTheme.colors.accent
                )
            }
        },
        topBar = { SimpleTopBar(navController = navController, title = stringResource(R.string.notifications)) }
    )
}

@Composable
fun NotificationSection(
    title: String,
    items: List<NotificationItem>,
    dividerColor: Color,
    trackColor: Color,
    primaryColor: Color
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        items.forEachIndexed { index, item ->
            NotificationToggleItem(
                item = item,
                trackColor = trackColor,
                primaryColor = CustomFrontendTheme.colors.accent
            )

            if (index < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    thickness = 1.dp,
                    color = dividerColor
                )
            }
        }
    }
}

data class NotificationItem(
    val icon: ImageVector,
    val label: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit
)

@Composable
fun NotificationToggleItem(
    item: NotificationItem,
    trackColor: Color,
    primaryColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(trackColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    item.icon,
                    contentDescription = item.label,
                    tint = CustomFrontendTheme.colors.accent
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = item.label,
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Switch(
            checked = item.checked,
            onCheckedChange = item.onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CustomFrontendTheme.colors.defaultText,
                checkedTrackColor = CustomFrontendTheme.colors.accent,
                uncheckedThumbColor = CustomFrontendTheme.colors.defaultText,
                uncheckedTrackColor = trackColor
            )
        )
    }
}
