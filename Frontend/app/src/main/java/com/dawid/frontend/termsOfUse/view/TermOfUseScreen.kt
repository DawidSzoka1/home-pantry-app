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
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfUseScreen(
    navController: NavController,
) {
    val scrollState = rememberScrollState()
    BaseScreen(
        primaryScreenName = stringResource(R.string.term_of_use),
        navController = navController,
        topTitle = stringResource(R.string.term_of_use),
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {

                Text(
                    text = "Last updated: [Date]",
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Please read these terms and conditions carefully before using Our Service.",
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                SectionTitle("Interpretation and Definitions")
                SectionBody(
                    "The words of which the initial letter is capitalized have meanings defined under the following conditions. The following definitions shall have the same meaning regardless of whether they appear in singular or in plural."
                )

                SectionTitle("Acknowledgment")
                SectionBody(
                    "These are the Terms and Conditions governing the use of this Service and the agreement that operates between You and the Company. These Terms and Conditions set out the rights and obligations of all users regarding the use of the Service.\n\n" +
                            "Your access to and use of the Service is conditioned on Your acceptance of and compliance with these Terms and Conditions. These Terms and Conditions apply to all visitors, users and others who access or use the Service.\n\n" +
                            "By accessing or using the Service You agree to be bound by these Terms and Conditions. If You disagree with any part of these Terms and Conditions then You may not access the Service.\n\n" +
                            "You represent that you are over the age of 18. The Company does not permit those under 18 to use the Service.\n\n" +
                            "Your access to and use of the Service is also conditioned on Your acceptance of and compliance with the Privacy Policy of the Company. Our Privacy Policy describes Our policies and procedures on the collection, use and disclosure of Your personal information when You use the Application or the Website and tells You about Your privacy rights and how the law protects You. Please read Our Privacy Policy carefully before using Our Service."
                )

                SectionTitle("Links to Other Websites")
                SectionBody(
                    "Our Service may contain links to third-party web sites or services that are not owned or controlled by the Company. The Company has no control over, and assumes no responsibility for, the content, privacy policies, or practices of any third party web sites or services.\n\n" +
                            "You further acknowledge and agree that the Company shall not be responsible or liable, directly or indirectly, for any damage or loss caused or alleged to be caused by or in connection with the use of or reliance on any such content, goods or services available on or through any such web sites or services.\n\n" +
                            "We strongly advise You to read the terms and conditions and privacy policies of any third-party web sites or services that You visit."
                )

                SectionTitle("Termination")
                SectionBody(
                    "We may terminate or suspend Your access immediately, without prior notice or liability, for any reason whatsoever, including without limitation if You breach these Terms and Conditions. Upon termination, Your right to use the Service will cease immediately."
                )

                Spacer(modifier = Modifier.height(40.dp))

            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.term_of_use),
                navController = navController
            )
        },
        bottomBar = {}
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = CustomFrontendTheme.colors.defaultText,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SectionBody(text: String) {
    Text(
        text = text,
        color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}