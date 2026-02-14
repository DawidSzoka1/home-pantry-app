package com.dawid.frontend.resetPassword.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.SuccessMessage
import com.dawid.frontend.global.views.errorMessages.ErrorBanner
import com.dawid.frontend.global.views.genericTextFields.OutlinedPasswordField
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.resetPassword.controller.ResetPasswordViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText

@Composable
fun ResetPasswordScreen(
    resetPasswordViewModel: ResetPasswordViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    resetPasswordViewModel.getString = { context.getString(it) }
    val state by resetPasswordViewModel.resetPasswordState.collectAsState()

    LaunchedEffect(state.success) {
        if (state.success) {
            kotlinx.coroutines.delay(2000)
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = "",
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.reset_password)
            )
        },
        bottomBar = {},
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
                            .padding(horizontal = 24.dp)
                            .imePadding(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.reset_password_desc),
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        if (!state.error.isNullOrEmpty()) {
                            ErrorBanner(message = state.error!!)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        OutlinedTextFieldWithIcon(
                            value = state.token,
                            onValueChange = { resetPasswordViewModel.onTokenChange(it) },
                            label = stringResource(R.string.reset_token),
                            placeholder = stringResource(R.string.enter_reset_token),
                            icon = Icons.Default.Key
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedPasswordField(
                            label = stringResource(R.string.new_password),
                            value = state.newPassword,
                            onValueChange = { resetPasswordViewModel.onNewPasswordChange(it) },
                            isVisible = state.newPasswordVisibility,
                            onVisibilityChange = { resetPasswordViewModel.onNewPasswordVisibleChange() },
                            placeholder = stringResource(R.string.enter_new_password)
                        )

                        OutlinedPasswordField(
                            label = stringResource(R.string.confirm_new_password),
                            value = state.confirmNewPassword,
                            onValueChange = { resetPasswordViewModel.onConfirmNewPasswordChange(it) },
                            isVisible = state.confirmNewPasswordVisibility,
                            onVisibilityChange = { resetPasswordViewModel.onConfirmNewPasswordVisibleChange() },
                            placeholder = stringResource(R.string.enter_confirm_new_password)
                        )

                        Text(
                            text = stringResource(R.string.password_requirements),
                            color = CustomFrontendTheme.colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { resetPasswordViewModel.resetPassword() },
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
                                text = stringResource(R.string.reset_password),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }

                    if (state.success) {
                        SuccessMessage(
                            message = stringResource(R.string.password_reset_success),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    )
}
