package com.dawid.frontend.global.views.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawid.frontend.R


@Composable
fun DrawerLogout() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: handle logout */ }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.Logout,
            contentDescription = stringResource(R.string.logout),
            tint = Color.Red
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(stringResource(R.string.logout), color = Color.Red, fontWeight = FontWeight.Bold)
    }
}