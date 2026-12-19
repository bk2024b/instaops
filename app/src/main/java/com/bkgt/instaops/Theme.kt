package com.bkgt.instaops

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Pal {
    val Bg = Color(0xFF0B0F14)
    val Card = Color(0xFF151B23)
    val Border = Color(0xFF263040)
    val Accent = Color(0xFF3B82F6)
    val Text = Color(0xFFE6EDF3)
    val Muted = Color(0xFF8B98A9)
    val Green = Color(0xFF22C55E)
    val Orange = Color(0xFFF97316)
    val Red = Color(0xFFEF4444)
    val Account = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFEC4899))
}

@Composable
fun InstaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Pal.Accent,
            onPrimary = Color.White,
            background = Pal.Bg,
            onBackground = Pal.Text,
            surface = Pal.Card,
            onSurface = Pal.Text,
            surfaceVariant = Pal.Card,
            onSurfaceVariant = Pal.Muted,
            outline = Pal.Border,
            surfaceContainer = Pal.Card,
            surfaceContainerHigh = Pal.Card,
            surfaceContainerHighest = Pal.Card,
        ),
        content = content
    )
}
