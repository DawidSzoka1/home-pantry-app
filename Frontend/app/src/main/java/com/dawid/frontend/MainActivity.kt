package com.dawid.frontend

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.notifications.view.NotificationsScreen
import com.dawid.frontend.privacySettings.view.PrivacySettingsScreen
import com.dawid.frontend.ui.theme.FrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent(context = this)
        }
    }
}

@SuppressLint("ContextCastToActivity")
@Composable
fun AppContent(context: Context, theme: Boolean = isSystemInDarkTheme()) {
    var isDarkTheme by remember { mutableStateOf(theme) }
    val activity = LocalContext.current as Activity
    val window = activity.window
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    LaunchedEffect(Unit) {
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    FrontendTheme(darkTheme = isDarkTheme, context = context) {
        val colors = LocalFrontendColors.current
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = colors.background
        ) {
            NavigationStack()
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PrivacySettingsScreen(rememberNavController())
}