package com.dawid.frontend.global.views.errorMessages

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.ErrorRed

/**
 * Reusable error message row component.
 * Displays an error icon followed by error text.
 *
 * @param message The error message to display
 * @param color The color for both icon and text (default: ErrorRed)
 * @param modifier Optional modifier for the Row
 */
@Composable
fun ErrorMessageRow(
    message: String?,
    color: Color = ErrorRed,
    modifier: Modifier = Modifier.padding(top = 4.dp, start = 4.dp)
) {
    if (!message.isNullOrEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "Error",
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = message,
                color = color,
                fontSize = 13.sp
            )
        }
    }
}
