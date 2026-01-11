package com.dawid.frontend.privacySettings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.*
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
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun PrivacySettingsScreen(
    navController: NavController = rememberNavController()
) {
    var analyticsConsent by remember { mutableStateOf(false) }
    var marketingConsent by remember { mutableStateOf(false) }
    var adsConsent by remember { mutableStateOf(false) }

    val deleteColor = Color(0xFFFF3B30)

    BaseScreen(
        primaryScreenName = stringResource(R.string.privacy_settings_title),
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                PrivacySection(
                    title = stringResource(R.string.privacy_settings_data_sharing),
                    items = listOf(
                        PrivacyItem(
                            icon = Icons.Default.Analytics,
                            title = stringResource(R.string.privacy_settings_analytics_consent),
                            description = stringResource(R.string.privacy_settings_analytics_description),
                            checked = analyticsConsent,
                            onCheckedChange = { analyticsConsent = it }
                        )
                    )
                )

                PrivacySection(
                    title = stringResource(R.string.privacy_settings_marketing_consents),
                    items = listOf(
                        PrivacyItem(
                            icon = Icons.Default.Campaign,
                            title = stringResource(R.string.privacy_settings_marketing_consent),
                            description = stringResource(R.string.privacy_settings_marketing_description),
                            checked = marketingConsent,
                            onCheckedChange = { marketingConsent = it }
                        )
                    )
                )

                PrivacySection(
                    title = stringResource(R.string.privacy_settings_personalization),
                    items = listOf(
                        PrivacyItem(
                            icon = Icons.Default.AdsClick,
                            title = stringResource(R.string.privacy_settings_ads_consent),
                            description = stringResource(R.string.privacy_settings_ads_description),
                            checked = adsConsent,
                            onCheckedChange = { adsConsent = it }
                        )
                    )
                )

                Spacer(Modifier.height(16.dp))

            }

        },
        topBar = { SimpleTopBar(title = stringResource(R.string.privacy_settings_title), navController = navController) },
        bottomBar = {
            Column {
                Text(
                    text = stringResource(R.string.privacy_settings_data_management),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.itemCard),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        stringResource(R.string.privacy_settings_export_data),
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = deleteColor.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.privacy_settings_delete_account), color = deleteColor, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(32.dp))
                TextButton(
                    onClick = { navController.navigate(Screen.PrivacyPolicy.route) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        stringResource(R.string.privacy_settings_read_policy),
                        color = CustomFrontendTheme.colors.accent
                    )
                }
            }
        },
    )
}

@Composable
fun PrivacySection(title: String, items: List<PrivacyItem>) {
    Text(
        text = title,
        color = CustomFrontendTheme.colors.defaultText,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
    items.forEach { item ->
        PrivacyToggleItem(item)
    }
}

data class PrivacyItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit
)

@Composable
fun PrivacyToggleItem(item: PrivacyItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CustomFrontendTheme.colors.accent.copy(0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    item.icon,
                    contentDescription = item.title,
                    tint = CustomFrontendTheme.colors.accent
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Switch(
            checked = item.checked,
            onCheckedChange = item.onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF53D22D)
            )
        )
    }
}