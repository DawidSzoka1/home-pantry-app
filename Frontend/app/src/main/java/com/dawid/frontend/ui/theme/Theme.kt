package com.dawid.frontend.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.dawid.frontend.dataStore.SettingsRepository

data class CustomColorSchema(
    val background: Color,
    val itemCard: Color,
    val iconBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val defaultText: Color,
    val accent: Color,
    val borderColor: Color
)

val CustomDarkColorSchema = CustomColorSchema(
    background = backgroundDark,
    itemCard = cardDark,
    iconBg = iconBgDark,
    textPrimary = textPrimaryDark,
    textSecondary = textSecondaryDark,
    defaultText = textDark,
    accent = accentDark,
    borderColor = borderColor
)
val CustomLightColorSchema = CustomColorSchema(
    background = backgroundLight,
    itemCard = cardLight,
    iconBg = iconBgDark,
    textPrimary = textPrimaryLight,
    textSecondary = textSecondaryLight,
    defaultText = textLight,
    accent = accentLight,
    borderColor = borderLight
)

val LocalFrontendColors = staticCompositionLocalOf { CustomDarkColorSchema }

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = backgroundDark,
    onBackground = cardDark,

    )

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = LightBeige

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun FrontendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    context: Context,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
//        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val repo = remember { SettingsRepository(context) }
    val themeMode by repo.themeModeFlow.collectAsState(initial = "system")
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val customColorSchema = if (dark) CustomDarkColorSchema else CustomLightColorSchema
    CompositionLocalProvider(LocalFrontendColors provides customColorSchema) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object CustomFrontendTheme {
    val colors: CustomColorSchema
        @Composable get() = LocalFrontendColors.current
}