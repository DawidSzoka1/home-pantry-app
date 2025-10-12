package com.dawid.frontend.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.presentation.Screen
import com.dawid.frontend.presentation.global.errorMessages.AuthErrorMessage
import com.dawid.frontend.presentation.global.genericTextFields.ClickableText
import com.dawid.frontend.presentation.global.genericTextFields.GoogleButton
import com.dawid.frontend.presentation.global.genericTextFields.LoginButton
import com.dawid.frontend.presentation.global.genericTextFields.PasswordField
import com.dawid.frontend.presentation.global.genericTextFields.LoginField

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    loginViewModel.getString = {it -> context.getString(it) }
    val loginUiState by loginViewModel.loginState.collectAsState()
    if(loginUiState.success){
        navController.navigate(route = Screen.Home.route)
    }
    Surface {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
        ) {
            Column{
                Text(
                    text = "Witamy w barcoder",
                )
                Image(
                    painter = painterResource(R.drawable.ic_launcher_),
                    contentDescription = ""
                )

            }
            AuthErrorMessage(message = loginUiState.error)
            Column{
                LoginField(
                    value = loginUiState.login,
                    onChange = { loginViewModel.onLoginChange(it) },
                    label = stringResource(R.string.login)
                )
                AuthErrorMessage(message = loginUiState.loginError)
            }
            Column{
                PasswordField(
                    value = loginUiState.password,
                    onChange = { loginViewModel.onPasswordChange(it) },
                    label = stringResource(R.string.password),
                    onSubmit = { loginViewModel.processLogin() }
                )
                AuthErrorMessage(message = loginUiState.passwordError)
            }
            LoginButton(
                label = stringResource(R.string.login_submit),
                onSubmit = { loginViewModel.processLogin() }
            )
            Text(
                text = "or"
            )
            GoogleButton(
                label = stringResource(R.string.login_google),
                onClick = { loginViewModel.processGoogleLogin() }
            )
            ClickableText(
                onClick = { navController.navigate(route = Screen.Register.route) },
                label = stringResource(R.string.create_account)
            )
        }

    }
}