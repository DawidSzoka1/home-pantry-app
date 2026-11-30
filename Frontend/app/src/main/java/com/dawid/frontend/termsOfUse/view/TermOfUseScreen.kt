package com.dawid.frontend.termsOfUse.view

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
import com.dawid.frontend.R
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfUseScreen(
    navController: NavController,
) {
    val scrollState = rememberScrollState()
    Scaffold(
        containerColor = CustomFrontendTheme.colors.background,
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.term_of_use),
                navController = navController
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            Text(
                text = "${stringResource(R.string.last_updated)}: [Date]",
                color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = stringResource(R.string.read_before_using),
                color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SectionTitle(stringResource(R.string.interpretation_definitions_title))
            SectionBody(stringResource(R.string.interpretation_definitions_body))

            SectionTitle(stringResource(R.string.acknowledgment_title))
            SectionBody(stringResource(R.string.acknowledgment_body))

            SectionTitle(stringResource(R.string.links_other_websites_title))
            SectionBody(stringResource(R.string.links_other_websites_body))

            SectionTitle(stringResource(R.string.termination_title))
            SectionBody(stringResource(R.string.termination_body))

            Spacer(modifier = Modifier.height(40.dp))

        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = CustomFrontendTheme.colors.defaultText,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SectionBody(text: String) {
    Text(
        text = text,
        color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}
