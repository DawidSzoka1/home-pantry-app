package com.dawid.frontend.passwordChange.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.global.views.genericTextFields.OutlinedPasswordField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.global.views.errorMessages.ErrorBanner
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.passwordChange.controller.PasswordChangeViewModel
import com.dawid.frontend.ui.theme.WhiteText

@Composable
fun PasswordChangeScreen(
    passwordChangeViewModel: PasswordChangeViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    passwordChangeViewModel.getString = { context.getString(it) }
    val state by passwordChangeViewModel.passwordChangeState.collectAsState()

    LaunchedEffect(state.success) {
        if (state.success) {
            SnackbarManager.showMessage(context.getString(R.string.password_changed_success))
            navController.popBackStack()
        }
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = "",
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.change_password)
            )
        },
        bottomBar = {},
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Spacer(Modifier.width(8.dp))

                    if (!state.error.isNullOrEmpty()) {
                        ErrorBanner(message = state.error!!)
                    }

                    OutlinedPasswordField(
                        label = stringResource(R.string.current_password),
                        value = state.password,
                        onValueChange = { passwordChangeViewModel.onPasswordChange(it) },
                        isVisible = state.passwordVisibility,
                        onVisibilityChange = { passwordChangeViewModel.onPasswordVisibleChange() },
                        placeholder = stringResource(R.string.enter_current_password)
                    )

                    OutlinedPasswordField(
                        label = stringResource(R.string.new_password),
                        value = state.newPassword,
                        onValueChange = { passwordChangeViewModel.onNewPasswordChange(it) },
                        isVisible = state.newPasswordVisibility,
                        onVisibilityChange = { passwordChangeViewModel.onNewPasswordVisibleChange() },
                        placeholder = stringResource(R.string.enter_new_password)
                    )

                    OutlinedPasswordField(
                        label = stringResource(R.string.confirm_new_password),
                        value = state.confirmNewPassword,
                        onValueChange = { passwordChangeViewModel.onConfirmNewPasswordChange(it) },
                        isVisible = state.confirmNewPasswordVisibility,
                        onVisibilityChange = { passwordChangeViewModel.onConfirmNewPasswordVisibleChange() },
                        placeholder = stringResource(R.string.enter_confirm_new_password)
                    )

                    Text(
                        text = stringResource(R.string.password_requirements),
                        color = CustomFrontendTheme.colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Button(
                            onClick = { passwordChangeViewModel.changePassword() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            enabled = !state.isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustomFrontendTheme.colors.accent,
                                contentColor = WhiteText
                            )
                        ) {
                            Text(stringResource(R.string.save_changes), fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(
                        onClick = { navController.navigate(Screen.ForgotPassword.route) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            stringResource(R.string.forgot_password),
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                }

            }
        }
    )
}
