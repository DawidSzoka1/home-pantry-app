package com.dawid.frontend.presentation.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.global.screen.BaseScreen
import com.dawid.frontend.R

@Composable
fun SettingScreen(
    settingViewModel: SettingViewModel,
    navController: NavController = rememberNavController()
) {
    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = stringResource(R.string.settings),
        content = { modifier ->
            Text(
                text = "settings",
                modifier = modifier
            )
        }

    )
}