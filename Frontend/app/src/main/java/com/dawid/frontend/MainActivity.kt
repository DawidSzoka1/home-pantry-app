package com.dawid.frontend

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.permission.PermissionRequester
import com.dawid.frontend.global.views.snackbar.GlobalSnackbar
import com.dawid.frontend.ui.theme.FrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors
import com.jakewharton.threetenabp.AndroidThreeTen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidThreeTen.init(this)
        ApiProvider.init(this)
        enableEdgeToEdge()
        val resetToken = parseResetToken(intent)
        setContent {
            AppContent(context = this, deepLinkResetToken = resetToken)
        }
    }

    private fun parseResetToken(intent: Intent?): String? {
        val data = intent?.data ?: return null
        if (data.scheme == "homepantry" && data.host == "reset-password") {
            return data.getQueryParameter("token")
        }
        return null
    }
}

@SuppressLint("ContextCastToActivity")
@Composable
fun AppContent(
    context: Context,
    theme: Boolean = isSystemInDarkTheme(),
    deepLinkResetToken: String? = null
) {
    var isDarkTheme by remember { mutableStateOf(theme) }
    val activity = LocalContext.current as Activity
    val window = activity.window
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    LaunchedEffect(Unit) {
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
    val permissionDataStore = PermissionDataStore(LocalContext.current)
    FrontendTheme(darkTheme = isDarkTheme, context = context) {
        val colors = LocalFrontendColors.current
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = colors.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                PermissionRequester(permissionDataStore)
                NavigationStack(
                    permissionDataStore = permissionDataStore,
                    deepLinkResetToken = deepLinkResetToken
                )
                GlobalSnackbar(modifier = Modifier.statusBarsPadding())
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
}