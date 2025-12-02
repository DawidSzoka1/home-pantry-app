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
import com.dawid.frontend.ui.theme.FrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors
import com.jakewharton.threetenabp.AndroidThreeTen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidThreeTen.init(this)
        ApiProvider.init(this)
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
    val permissionDataStore = PermissionDataStore(LocalContext.current)
    FrontendTheme(darkTheme = isDarkTheme, context = context) {
        val colors = LocalFrontendColors.current
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = colors.background
        ) {
            PermissionRequester(permissionDataStore)
            NavigationStack(permissionDataStore=permissionDataStore)
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
}