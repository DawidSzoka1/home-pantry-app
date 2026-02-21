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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import android.content.Intent
import com.dawid.frontend.MainActivity
import com.dawid.frontend.R
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.cache.CacheManager
import com.dawid.frontend.security.CredentialManager
import kotlinx.coroutines.launch


@Composable
fun DrawerLogout(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.logout_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    scope.launch {
                        try {
                            ApiProvider.create<AuthService>().logout()
                        } catch (_: Exception) { }
                        CacheManager.clearAll()
                        CredentialManager(context).clearTokens()
                        SnackbarManager.showMessage(context.getString(R.string.logout_success))
                        val intent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        context.startActivity(intent)
                    }
                }) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true }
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