package com.dawid.frontend.presentation.settings.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.global.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.dataStore.SettingsRepository
import com.dawid.frontend.presentation.settings.SettingsViewModel
import com.dawid.frontend.presentation.settings.SettingsViewModelFactory
import com.dawid.frontend.ui.theme.LocalFrontendColors

@Composable
fun SettingScreen(
    settingViewModel: SettingsViewModel,
    navController: NavController = rememberNavController(),
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val colors = LocalFrontendColors.current
    val themeMode by settingViewModel.themeMode.collectAsState()

    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topBar = { SettingsTopBar(navController, colors.defaultText)},
        topTitle = stringResource(R.string.settings),
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Wersja aplikacji 1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.defaultText.copy(alpha = 0.6f)
                )
            }
        },
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.background)
            ) {
                item { SectionHeader(stringResource(R.string.section_looks)) }

                item {
                    SettingToggleItem(
                        icon = Icons.Outlined.DarkMode,
                        title = stringResource(R.string.dark_theme),
                        checked = isDark,
                        onCheckedChange = { mode -> settingViewModel.setThemeMode(mode) }
                    )
                }

                item { SectionHeader(stringResource(R.string.section_general)) }

                item {
                    SettingItem(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.notifications)
                    )
                }
                item {
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))

                    SettingItem(
                        icon = Icons.Outlined.Person,
                        title = stringResource(R.string.account)
                    )

                }

                item { SectionHeader(stringResource(R.string.section_info)) }

                item {
                    SettingItem(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = stringResource(R.string.help_and_support)
                    )
                }
                item {
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))
                    SettingItem(
                        icon = Icons.Outlined.Info,
                        title = stringResource(R.string.about_app)
                    )
                }
            }
        }

    )
}