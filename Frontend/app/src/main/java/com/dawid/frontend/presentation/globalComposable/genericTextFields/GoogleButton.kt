package com.dawid.frontend.presentation.globalComposable.genericTextFields

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R

@Composable
fun GoogleButton(
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton (
        onClick=onClick,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(2.dp, Color.LightGray),
    ) {
        Image(
            painter = painterResource(R.drawable.android_light_rd_na),
            contentDescription = "G"
        )

        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text=label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}