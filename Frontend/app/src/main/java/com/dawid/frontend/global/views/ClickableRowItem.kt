package com.dawid.frontend.global.views

import android.graphics.Color
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun ClickableRowItem(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed)
            CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)
        else
            CustomFrontendTheme.colors.background,
        label = "pressAnim"
    )
//    fun customRipple(
//        color : ColorProducer,
//        bounded : Boolean = true,
//        radius : Dp = Dp.Unspecified,
//        rippleAlpha: RippleAlpha = CustomAlpha
//    ): IndicationNodeFactory {
//        return CustomNodeFactory(bounded, radius, color, rippleAlpha)
//    }

    Box(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .clickable(
                enabled = onClick != null,
                interactionSource = interactionSource,
                onClick = { onClick?.invoke() },
                indication = ripple(
                    color = CustomFrontendTheme.colors.accent,
                    radius = 0.4.dp,
                    bounded = false

                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Ikona
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = CustomFrontendTheme.colors.accent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent
                )
            }

            Spacer(Modifier.width(16.dp))

            // Tekst
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
                color = CustomFrontendTheme.colors.defaultText
            )

            // Strzałka
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.5f)
            )
        }
    }
}