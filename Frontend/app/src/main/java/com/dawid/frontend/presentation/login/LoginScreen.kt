package com.dawid.frontend.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R
import com.dawid.frontend.presentation.globalComposable.genericTextFields.LoginButton
import com.dawid.frontend.presentation.globalComposable.genericTextFields.PasswordField
import com.dawid.frontend.presentation.globalComposable.genericTextFields.LoginField

@Composable
fun LoginScreen(loginViewModel: LoginViewModel) {
    val loginUiState by loginViewModel.loginState.collectAsState()
    Surface {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
        ) {
            LoginField(
                value = loginUiState.login,
                onChange = { loginViewModel.onLoginChange(it) },
                label = stringResource(R.string.login)
            )
            PasswordField(
                value = loginUiState.password,
                onChange = { loginViewModel.onPasswordChange(it) },
                label = stringResource(R.string.password),
                onSubmit = { loginViewModel.processLogin() }
            )
            LoginButton(
                label = stringResource(R.string.login_submit),
                onSubmit = { loginViewModel.processLogin() }
            )
        }

    }
}