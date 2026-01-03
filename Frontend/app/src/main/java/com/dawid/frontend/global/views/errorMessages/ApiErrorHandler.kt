package com.dawid.frontend.global.views.errorMessages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.global.state.BaseUiState
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import kotlinx.coroutines.delay

/**
 * Banner displayed at the top of screen when there's an API error.
 * Auto-dismisses after specified duration.
 *
 * @param error The error message to display
 * @param onDismiss Callback when banner is dismissed
 * @param onRetry Optional callback for retry action
 * @param autoDismissMillis Auto-dismiss delay (0 to disable)
 */
@Composable
fun ApiErrorBanner(
    error: String?,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
    autoDismissMillis: Long = 5000L
) {
    // Auto-dismiss after delay
    if (error != null && autoDismissMillis > 0) {
        LaunchedEffect(error) {
            delay(autoDismissMillis)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = error != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = ErrorRed.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = error ?: "",
                    color = ErrorRed,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )

                if (onRetry != null) {
                    IconButton(
                        onClick = {
                            onDismiss()
                            onRetry()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.retry),
                            tint = ErrorRed
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = ErrorRed
                    )
                }
            }
        }
    }
}

/**
 * Full-screen error view with retry option.
 * Use when entire screen fails to load.
 *
 * @param message Error message to display
 * @param onRetry Callback when retry button is clicked
 */
@Composable
fun FullScreenError(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CustomFrontendTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.load_error),
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.retry))
            }
        }
    }
}

/**
 * Composable wrapper that handles error display based on BaseUiState.
 * Shows error banner for non-critical errors, full screen for critical ones.
 *
 * @param state The UI state implementing BaseUiState
 * @param onClearError Callback to clear error from state
 * @param onRetry Optional retry callback
 * @param showFullScreenOnEmpty If true, shows full screen error when list is empty and has error
 * @param content The main content to display
 */
@Composable
fun <T : BaseUiState> ErrorAwareContent(
    state: T,
    onClearError: () -> Unit,
    onRetry: (() -> Unit)? = null,
    showFullScreenOnEmpty: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Check if we should show full screen error
        val showFullScreen = state.error != null &&
                showFullScreenOnEmpty &&
                (state as? com.dawid.frontend.global.state.PaginatedUiState<*>)?.isEmpty == true

        if (showFullScreen && state.error != null) {
            FullScreenError(
                message = state.error!!,
                onRetry = {
                    onClearError()
                    onRetry?.invoke()
                }
            )
        } else {
            // Show main content with error banner overlay
            content()

            // Error banner at top
            ApiErrorBanner(
                error = state.error,
                onDismiss = onClearError,
                onRetry = onRetry
            )
        }
    }
}
