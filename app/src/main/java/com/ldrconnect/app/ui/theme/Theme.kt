package com.ldrconnect.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFE91E63),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD7E5),
    onPrimaryContainer = Color(0xFF3E001F),
    secondary = Color(0xFF9C27B0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E5F5),
    onSecondaryContainer = Color(0xFF320043),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF1C1B1F)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB0CC),
    onPrimary = Color(0xFF5E1133),
    primaryContainer = Color(0xFF7D294A),
    onPrimaryContainer = Color(0xFFFFD9E3),
    secondary = Color(0xFFE1BEE7),
    onSecondary = Color(0xFF4A0B5C),
    secondaryContainer = Color(0xFF662074),
    onSecondaryContainer = Color(0xFFF3E5F5)
)

@Composable
fun LDRConnectTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
