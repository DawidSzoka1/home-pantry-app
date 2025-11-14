package com.dawid.frontend.global.views.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun SettingsSection(currentRoute: String?, navController: NavController) {
    var expanded by remember { mutableStateOf(false) }
    val bgColor =
        if (currentRoute == Screen.Setting.route) CustomFrontendTheme.colors.accent.copy(alpha = 0.15f) else Color.Transparent
    val textColor =
        if (currentRoute == Screen.Setting.route) CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.defaultText
    val settingsItems = listOf(
        mapOf(
            "title" to stringResource(R.string.account),
            "icon" to Icons.Outlined.Person,
            "route" to Screen.Account.route
        ),
        mapOf(
            "title" to stringResource(R.string.notifications),
            "icon" to Icons.Outlined.Notifications,
            "route" to Screen.Notification.route
        ),
        mapOf(
            "title" to stringResource(R.string.help_and_support),
            "icon" to Icons.AutoMirrored.Outlined.HelpOutline,
            "route" to Screen.Support.route
        ),
        mapOf(
            "title" to stringResource(R.string.about_app),
            "icon" to Icons.Outlined.Info,
            "route" to Screen.About.route
        ),
        mapOf(
            "title" to stringResource(R.string.privacy_policy),
            "icon" to Icons.Outlined.PrivacyTip,
            "route" to Screen.PrivacyPolicy.route
        ),
        mapOf(
            "title" to "Privacy Settings",
            "icon" to Icons.Outlined.AdminPanelSettings,
            "route" to Screen.PrivacySettings.route

        ),
        mapOf(
            "title" to stringResource(R.string.term_of_use),
            "icon" to Icons.AutoMirrored.Outlined.Article,
            "route" to Screen.TermOfUse.route
        ),
        mapOf(
            "title" to "Licencje",
            "icon" to Icons.Outlined.Description,
            "route" to "settings/licenses"
        )
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 16.dp)
                .background(color = bgColor),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clickable { navController.navigate(route = Screen.Setting.route) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    stringResource(R.string.settings),
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Zwiń" else "Rozwiń",
                    tint = CustomFrontendTheme.colors.accent
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column {
                settingsItems.forEach { item ->
                    val title = item["title"] as String
                    val icon = item["icon"] as ImageVector
                    val route = item["route"] as String
                    val bgColor =
                        if (currentRoute == route) CustomFrontendTheme.colors.accent.copy(alpha = 0.15f) else Color.Transparent
                    val textColor =
                        if (currentRoute == route) CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.defaultText
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clickable(
                                enabled = true,
                                onClick = { navController.navigate(route = route) })
                            .padding(start = 56.dp, end = 16.dp)
                            .background(color = bgColor),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = CustomFrontendTheme.colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = title,
                            color = textColor,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

    }
}