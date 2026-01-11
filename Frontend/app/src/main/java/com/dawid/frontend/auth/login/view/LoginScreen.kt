package com.dawid.frontend.auth.login.view

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.genericTextFields.OutlinedPasswordField
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.auth.login.controller.LoginViewModel
import com.dawid.frontend.global.views.SuccessMessage
import com.dawid.frontend.global.views.errorMessages.ErrorBanner
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorColor

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel(),
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    loginViewModel.getString = { it -> context.getString(it) }
    val loginUiState by loginViewModel.loginState.collectAsState()
    if (loginUiState.success) {
        navController.navigate(route = Screen.Home.route)
    }
    val message = Screen.Args.REGISTER_SUCCESS



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CustomFrontendTheme.colors.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        CustomFrontendTheme.colors.accent.copy(alpha = 0.2f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_round),
                    contentDescription = "",
                    modifier = Modifier.size(72.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.welcome_back),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.login_to_continue),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
            if (!loginUiState.error.isNullOrEmpty()) {
                ErrorBanner(message = loginUiState.error!!)
                Spacer(modifier = Modifier.height(10.dp))
            }
            OutlinedTextFieldWithIcon(
                value = loginUiState.login,
                onValueChange = { loginViewModel.onLoginChange(it) },
                label = stringResource(R.string.login),
                placeholder = stringResource(R.string.put_login),
                icon = Icons.Default.Person,
                isError = !loginUiState.loginError.isNullOrEmpty(),
                errorMessage = loginUiState.loginError
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedPasswordField(
                label = stringResource(R.string.password),
                value = loginUiState.password,
                onValueChange = { loginViewModel.onPasswordChange(it) },
                isVisible = loginUiState.passwordVisible,
                onVisibilityChange = { loginViewModel.onVisibleChange() },
                placeholder = stringResource(R.string.put_password),
                isError = !loginUiState.passwordError.isNullOrEmpty(),
                errorMessage = loginUiState.passwordError
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.forgot_password),
                color = CustomFrontendTheme.colors.accent,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(
                        enabled = true,
                        onClick = { navController.navigate(route = Screen.ForgotPassword.route) })
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { loginViewModel.processLogin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    stringResource(R.string.login_submit),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.no_account),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp
            )
            Text(
                text = stringResource(R.string.create_account),
                color = CustomFrontendTheme.colors.accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(
                    enabled = true,
                    onClick = { navController.navigate(Screen.Register.route) }
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.app_version_copyright),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 10.sp
            )
        }
        if (message != "") {
            SuccessMessage(
                message = message,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )
        }
    }
}