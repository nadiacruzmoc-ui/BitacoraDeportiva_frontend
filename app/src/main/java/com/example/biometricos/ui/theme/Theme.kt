package com.example.biometricos.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = VerdeNeon,
    secondary = AzulMétrica,
    tertiary = Pink80,
    background = FondoOscuro,
    surface = SuperficieTarjeta,
    onPrimary = FondoOscuro,
    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal
)

@Composable
fun BiometricosTheme(
    darkTheme: Boolean = true, // Forzamos el modo oscuro para look deportivo
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}