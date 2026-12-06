package com.hanzdev.nusav.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NusavDarkColors = darkColorScheme(
    primary = Color(0xFF5EE6CF),
    onPrimary = Color(0xFF00372F),
    primaryContainer = Color(0xFF0F4D44),
    onPrimaryContainer = Color(0xFFA4F8EA),
    secondary = Color(0xFFB1CCC4),
    onSecondary = Color(0xFF1C3530),
    secondaryContainer = Color(0xFF2B4740),
    onSecondaryContainer = Color(0xFFCDE8E0),
    tertiary = Color(0xFF9CD6C8),
    onTertiary = Color(0xFF0B3A33),
    tertiaryContainer = Color(0xFF1F4840),
    onTertiaryContainer = Color(0xFFB8F1E4),
    background = Color(0xFF0E1A17),
    onBackground = Color(0xFFE0EDE8),
    surface = Color(0xFF0E1A17),
    onSurface = Color(0xFFE0EDE8),
    surfaceVariant = Color(0xFF1A2A25),
    onSurfaceVariant = Color(0xFFA9BDB6),
    outline = Color(0xFF55706A),
    outlineVariant = Color(0xFF2E433D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun NusavTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = NusavDarkColors,
        content = content
    )
}
