package com.example.ucp2pam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet TernakKU: hijau sage (utama), amber (aksen), latar krem.
private val TernakColors = lightColorScheme(
    primary = Color(0xFF2F6B4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EBDD),
    onPrimaryContainer = Color(0xFF0F2E20),
    secondary = Color(0xFFB7791F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E7CC),
    onSecondaryContainer = Color(0xFF3D2800),
    background = Color(0xFFFAF7F0),
    onBackground = Color(0xFF1F2A24),
    surface = Color.White,
    onSurface = Color(0xFF1F2A24),
    surfaceVariant = Color(0xFFE9EFE9),
    onSurfaceVariant = Color(0xFF55625A),
    outline = Color(0xFFB9C3BC),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFBE3E1),
    onErrorContainer = Color(0xFF5C0F0B)
)

@Composable
fun UCP2PAMTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakColors,
        typography = Typography, // dari Type.kt bawaan project
        content = content
    )
}