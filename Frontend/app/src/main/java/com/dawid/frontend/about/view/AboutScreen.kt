package com.dawid.frontend.about.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {

    BaseScreen(
        primaryScreenName = stringResource(R.string.about_app),
        navController = navController,
        topTitle = stringResource(R.string.about_app),
        content = { modifier ->
            Box(modifier = modifier) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        AboutItem(
                            iconName = "info",
                            title = stringResource(R.string.version),
                            description = stringResource(R.string.version_number),
                            onClick = {}
                        )
                        AboutItem(
                            iconName = "shield",
                            title = stringResource(R.string.privacy_policy),
                            description = null,
                            onClick = { navController.navigate(Screen.PrivacyPolicy.route) }
                        )
                        AboutItem(
                            iconName = "description",
                            title = stringResource(R.string.term_of_use),
                            description = null,
                            onClick = { navController.navigate(Screen.TermOfUse.route) }
                        )
                        AboutItem(
                            iconName = "code",
                            title = stringResource(R.string.open_source_licenses),
                            description = null,
                            onClick = { navController.navigate(Screen.OpenSourceLicenses.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = stringResource(R.string.thanks),
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = stringResource(R.string.thanks_description),
                            color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.about_app),
                navController = navController
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.created_by),
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
    )
}
