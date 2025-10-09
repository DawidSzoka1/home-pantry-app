package com.dawid.frontend.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.presentation.Screen
import com.dawid.frontend.presentation.globalComposable.genericTextFields.ClickableText
import com.dawid.frontend.presentation.globalComposable.genericTextFields.LoginButton
import com.dawid.frontend.presentation.globalComposable.genericTextFields.LoginField
import com.dawid.frontend.presentation.globalComposable.genericTextFields.PasswordField

@Composable
fun RegisterScreen(registerViewModel: RegisterViewModel, navController: NavController) {
    val registerState by registerViewModel.registerState.collectAsState()
    Surface {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
        ) {
            LoginField(
                value = registerState.login,
                onChange = { registerViewModel.onChangeLogin(it) },
                label = stringResource(R.string.login)
            )
            PasswordField(
                value = registerState.password,
                onChange = { registerViewModel.onChangePassword(it) },
                label = stringResource(R.string.password),
                isLast = false
            )
            PasswordField(
                value = registerState.repeatPassword,
                onChange = { registerViewModel.onChangeRepeatPassword(it) },
                label = stringResource(R.string.repeat_password),
                onSubmit = { registerViewModel.onSubmit() }
            )
            LoginButton(
                label = stringResource(R.string.register_submit),
                onSubmit = { registerViewModel.onSubmit() }
            )
            ClickableText(
                onClick = {navController.navigate(route = Screen.Login.route)},
                label = stringResource(R.string.login)
            )
        }
    }

}