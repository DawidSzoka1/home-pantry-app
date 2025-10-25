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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.forgotPassword.controller.ForgotPasswordViewModel
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun ForgotPasswordScreen(
    forgotPasswordViewModel: ForgotPasswordViewModel,
    navController: NavController
) {
    val forgotPasswordState by forgotPasswordViewModel.forgotPasswordState.collectAsState()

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
                    modifier = Modifier
                        .fillMaxSize(),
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

                        OutlinedTextFieldWithIcon(
                            value = forgotPasswordState.email,
                            onValueChange = { forgotPasswordViewModel.onEmailChange(it) },
                            label = stringResource(R.string.e_mail),
                            placeholder = stringResource(R.string.put_email),
                            icon = Icons.Default.Email,
                            isError = !forgotPasswordState.error.isNullOrEmpty(),
                            errorMassage = forgotPasswordState.error
                        )


                        Spacer(modifier = Modifier.height(48.dp))

                        Button(
                            onClick = { forgotPasswordViewModel.onSubmit() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustomFrontendTheme.colors.defaultText,
                                contentColor = CustomFrontendTheme.colors.background
                            ),
                            shape = RoundedCornerShape(12.dp),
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

                }
            }
        },
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.forgot_password)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = { navController.navigate(route = Screen.Login.route) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CustomFrontendTheme.colors.accent,
                        contentColor = CustomFrontendTheme.colors.background
                    )
                ) {
                    Text(
                        text = stringResource(R.string.go_back_login),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    )


}