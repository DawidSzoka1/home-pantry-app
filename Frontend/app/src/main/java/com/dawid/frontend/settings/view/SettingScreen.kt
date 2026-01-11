package com.dawid.frontend.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.settings.controller.SettingsViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun SettingScreen(
    settingViewModel: SettingsViewModel,
    navController: NavController = rememberNavController()
) {
    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topBar = { SimpleTopBar(navController, stringResource(R.string.settings)) },
        topTitle = stringResource(R.string.settings),
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.app_version),
                    style = MaterialTheme.typography.bodySmall,
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.6f)
                )
            }
        },
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background)
            ) {
                item { SectionHeader(stringResource(R.string.section_looks)) }

                item {
                    SettingToggleItem(
                        icon = Icons.Outlined.DarkMode,
                        title = stringResource(R.string.dark_theme),
                        viewModel = settingViewModel
                    )
                }

                item { SectionHeader(stringResource(R.string.section_general)) }

                item {
                    SettingItem(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.notifications),
                        onClick = { navController.navigate(route = Screen.Notification.route) }
                    )
                }
                item {
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))

                    SettingItem(
                        icon = Icons.Outlined.Person,
                        title = stringResource(R.string.account),
                        onClick = { navController.navigate(route = Screen.Account.route) }
                    )

                }
//                item {
//                    ClickableRowItem(
//                        icon =Icons.Outlined.Person,
//                        title = "test",
//                        onClick = { }
//                    )
//                }

                item { SectionHeader(stringResource(R.string.section_info)) }

                item {
                    SettingItem(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = stringResource(R.string.help_and_support),
                        onClick = { navController.navigate(route = Screen.Support.route) }
                    )
                }
                item {
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))
                    SettingItem(
                        icon = Icons.Outlined.Info,
                        title = stringResource(R.string.about_app),
                        onClick = { navController.navigate(route = Screen.About.route) }
                    )
                }
            }
        }

    )
}