package com.dawid.frontend.auth.register.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.global.views.genericTextFields.OutlinedPasswordField
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.ui.theme.PasswordStrengthMedium
import com.dawid.frontend.ui.theme.PasswordStrengthStrong
import com.dawid.frontend.ui.theme.PasswordStrengthWeak
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.auth.register.controller.RegisterViewModel
import com.dawid.frontend.global.views.errorMessages.ErrorBanner
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RegisterScreen(
    registerViewModel: RegisterViewModel = viewModel(),
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    registerViewModel.getString = { it -> context.getString(it) }
    val registerState by registerViewModel.registerState.collectAsState()
    if (registerState.success) {
        Screen.Args.REGISTER_SUCCESS = context.getString(R.string.register_success)
        navController.navigate(route = Screen.Login.route)
    }
    val passwordStrength = when {
        registerState.password.length > 10 -> 1f to PasswordStrengthStrong // green
        registerState.password.length > 6 -> 0.5f to PasswordStrengthMedium // yellow
        registerState.password.isNotEmpty() -> 0.25f to PasswordStrengthWeak// red
        else -> 0f to CustomFrontendTheme.colors.borderColor
    }
    val passwordsMatch = registerState.password == registerState.confirmPassword
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CustomFrontendTheme.colors.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = CustomFrontendTheme.colors.defaultText
                    )
                }
                Text(
                    stringResource(R.string.register_title),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(48.dp))
            }

            if (!registerState.error.isNullOrEmpty()) {
                ErrorBanner(message = registerState.error!!)
            }

            Spacer(Modifier.height(24.dp))
            OutlinedTextFieldWithIcon(
                value = registerState.login,
                onValueChange = { registerViewModel.onLoginChange(it) },
                label = stringResource(R.string.login),
                placeholder = stringResource(R.string.put_login),
                icon = Icons.Default.Person,
                isError = !registerState.loginError.isNullOrEmpty(),
                errorMessage = registerState.loginError
            )

            OutlinedTextFieldWithIcon(
                value = registerState.email,
                onValueChange = { registerViewModel.onEmailChange(it) },
                label = stringResource(R.string.e_mail),
                placeholder = stringResource(R.string.put_email),
                icon = Icons.Default.Email,
                isError = !registerState.emailError.isNullOrEmpty(),
                errorMessage = registerState.emailError
            )

            OutlinedPasswordField(
                label = stringResource(R.string.password),
                value = registerState.password,
                onValueChange = { registerViewModel.onPasswordChange(it) },
                isVisible = registerState.passwordVisible,
                onVisibilityChange = { registerViewModel.onPasswordVisibleChange() },
                placeholder = stringResource(R.string.put_password),
                strengthPair = passwordStrength,
                isError = !registerState.passwordError.isNullOrEmpty(),
                errorMessage = registerState.passwordError
            )

            OutlinedPasswordField(
                label = stringResource(R.string.confirm_password),
                value = registerState.confirmPassword,
                onValueChange = { registerViewModel.onConfirmPasswordChange(it) },
                isVisible = registerState.confirmVisible,
                onVisibilityChange = { registerViewModel.onConfirmVisibleChange() },
                placeholder = stringResource(R.string.put_confirm_password),
                isError = !registerState.passwordError.isNullOrEmpty(),
                errorMessage = registerState.passwordError
            )


            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { registerViewModel.onSubmit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    stringResource(R.string.register_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(
                thickness = DividerDefaults.Thickness,
                color = CustomFrontendTheme.colors.textSecondary
            )
            Spacer(Modifier.height(6.dp))
            val clickText = stringResource(R.string.register_click)
            val titleText = stringResource(R.string.register_title)
            val acceptText = stringResource(R.string.register_accept)
            val policyText = stringResource(R.string.register_policy)
            val andText = stringResource(R.string.and)
            val statuteText = stringResource(R.string.statute)

            val normalStyle = SpanStyle(
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
            val linkStyle = SpanStyle(
                color = CustomFrontendTheme.colors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            )

            val annotatedString = buildAnnotatedString {
                withStyle(normalStyle) { append("$clickText '$titleText', $acceptText ") }
                pushStringAnnotation(tag = "POLICY", annotation = "policy")
                withStyle(linkStyle) { append(policyText) }
                pop()
                withStyle(normalStyle) { append(" $andText ") }
                pushStringAnnotation(tag = "STATUTE", annotation = "statute")
                withStyle(linkStyle) { append(statuteText) }
                pop()
                withStyle(normalStyle) { append(".") }
            }

            ClickableText(
                text = annotatedString,
                style = androidx.compose.ui.text.TextStyle(
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                ),
                onClick = { offset ->
                    annotatedString.getStringAnnotations("POLICY", offset, offset)
                        .firstOrNull()?.let {
                            navController.navigate(Screen.PrivacyPolicy.route)
                        }
                    annotatedString.getStringAnnotations("STATUTE", offset, offset)
                        .firstOrNull()?.let {
                            navController.navigate(Screen.TermOfUse.route)
                        }
                }
            )
        }
    }
}
