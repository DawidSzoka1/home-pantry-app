package com.dawid.frontend.forgotPassword.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.forgotPassword.controller.ForgotPasswordViewModel
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.SuccessMessage
import com.dawid.frontend.global.views.errorMessages.ErrorBanner
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText


@Composable
fun ForgotPasswordScreen(
    forgotPasswordViewModel: ForgotPasswordViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    forgotPasswordViewModel.getString = { context.getString(it) }
    val state by forgotPasswordViewModel.forgotPasswordState.collectAsState()

    LaunchedEffect(state.success) {
        if (state.success) {
            kotlinx.coroutines.delay(2000)
            navController.navigate(Screen.ResetPassword.route)
        }
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = stringResource(R.string.forgot_password),
        content = { modifier ->
            Surface(
                modifier = modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background),
                color = CustomFrontendTheme.colors.background
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.forgot_password_desc),
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        if (!state.error.isNullOrEmpty()) {
                            ErrorBanner(message = state.error!!)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        OutlinedTextFieldWithIcon(
                            value = state.email,
                            onValueChange = { forgotPasswordViewModel.onEmailChange(it) },
                            label = stringResource(R.string.e_mail),
                            placeholder = stringResource(R.string.put_email),
                            icon = Icons.Default.Email,
                            isError = !state.error.isNullOrEmpty(),
                            errorMessage = null
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        Button(
                            onClick = { forgotPasswordViewModel.onSubmit() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustomFrontendTheme.colors.accent,
                                contentColor = WhiteText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !state.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.send_forgot_password),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.height(48.dp))
                    }

                    if (state.success) {
                        SuccessMessage(
                            message = stringResource(R.string.forgot_password_email_sent),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                        )
                    }
                }
            }
        },
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.forgot_password)
            )
        },
        bottomBar = {}
    )
}
