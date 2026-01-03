package com.dawid.frontend.global.views.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.global.views.errorMessages.ApiErrorBanner
import com.dawid.frontend.global.views.genericTextFields.OutlinedPasswordField
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Form text field with icon and error handling.
 * Wraps OutlinedTextFieldWithIcon with consistent styling.
 */
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    error: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedTextFieldWithIcon(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        icon = icon,
        isError = !error.isNullOrEmpty(),
        errorMessage = error,
        modifier = modifier
    )
}

/**
 * Form password field with visibility toggle and error handling.
 * Wraps OutlinedPasswordField with consistent styling.
 */
@Composable
fun FormPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isVisible: Boolean,
    onVisibilityChange: () -> Unit,
    error: String? = null,
    strengthPair: Pair<Float, Color>? = null,
    modifier: Modifier = Modifier
) {
    OutlinedPasswordField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        isVisible = isVisible,
        onVisibilityChange = onVisibilityChange,
        isError = !error.isNullOrEmpty(),
        errorMessage = error,
        strengthPair = strengthPair
    )
}

/**
 * Form submit button with loading state.
 */
@Composable
fun FormSubmitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CustomFrontendTheme.colors.accent,
            disabledContainerColor = CustomFrontendTheme.colors.accent.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = CustomFrontendTheme.colors.defaultText,
                modifier = Modifier.height(24.dp)
            )
        } else {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CustomFrontendTheme.colors.defaultText
            )
        }
    }
}

/**
 * Form section with optional error banner at top.
 */
@Composable
fun FormSection(
    error: String?,
    onClearError: () -> Unit,
    onRetry: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ApiErrorBanner(
            error = error,
            onDismiss = onClearError,
            onRetry = onRetry
        )
        content()
    }
}

/**
 * Spacing between form fields.
 */
@Composable
fun FormSpacer(height: Int = 16) {
    Spacer(modifier = Modifier.height(height.dp))
}
