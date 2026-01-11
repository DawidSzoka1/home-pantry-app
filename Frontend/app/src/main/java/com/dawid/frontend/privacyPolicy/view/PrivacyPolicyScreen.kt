package com.dawid.frontend.privacyPolicy.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    BaseScreen(
        primaryScreenName = stringResource(R.string.privacy_policy),
        navController = navController,
        topTitle = stringResource(R.string.privacy_policy),
        content = {
            modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                SectionTitle(stringResource(R.string.privacy_policy_section_1_title))
                SectionBody(stringResource(R.string.privacy_policy_section_1_body))

                SectionTitle(stringResource(R.string.privacy_policy_section_2_title))
                SectionBody(stringResource(R.string.privacy_policy_section_2_body))

                SectionTitle(stringResource(R.string.privacy_policy_section_3_title))
                BulletList(
                    listOf(
                        stringResource(R.string.privacy_policy_section_3_item_1),
                        stringResource(R.string.privacy_policy_section_3_item_2),
                        stringResource(R.string.privacy_policy_section_3_item_3)
                    )
                )

                SectionTitle(stringResource(R.string.privacy_policy_section_4_title))
                BulletList(
                    listOf(
                        stringResource(R.string.privacy_policy_section_4_item_1),
                        stringResource(R.string.privacy_policy_section_4_item_2),
                        stringResource(R.string.privacy_policy_section_4_item_3),
                        stringResource(R.string.privacy_policy_section_4_item_4)
                    )
                )

                SectionTitle(stringResource(R.string.privacy_policy_section_5_title))
                BulletList(
                    listOf(
                        stringResource(R.string.privacy_policy_section_5_item_1),
                        stringResource(R.string.privacy_policy_section_5_item_2),
                        stringResource(R.string.privacy_policy_section_5_item_3),
                        stringResource(R.string.privacy_policy_section_5_item_4),
                        stringResource(R.string.privacy_policy_section_5_item_5)
                    )
                )
                SectionBody(stringResource(R.string.privacy_policy_section_5_contact))

                SectionTitle(stringResource(R.string.privacy_policy_section_6_title))
                SectionBody(stringResource(R.string.privacy_policy_section_6_body))

                SectionTitle(stringResource(R.string.privacy_policy_section_7_title))
                SectionBody(stringResource(R.string.privacy_policy_section_7_body))

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.privacy_policy_last_updated),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        topBar = { SimpleTopBar(
            title = stringResource(R.string.privacy_policy),
            navController=navController
        ) },
        bottomBar = {}
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = CustomFrontendTheme.colors.defaultText,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(bottom = 4.dp, top = 12.dp)
    )
}

@Composable
fun SectionBody(text: String) {
    Text(
        text = text,
        color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun BulletList(items: List<String>) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        items.forEach { item ->
            Row(modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)) {
                Text("• ", color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f))
                Text(
                    text = item,
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}