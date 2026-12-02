package com.example.adalah.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF1A237E)
private val Gold = Color(0xFFC5A059)
private val Light = Color(0xFFF8F9FA)

@Composable
fun AdalahTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val scheme = if (dark) darkColorScheme(primary=Navy, secondary=Gold) else lightColorScheme(primary=Navy, secondary=Gold, background=Light, surface=Light)
    MaterialTheme(colorScheme=scheme, typography=Typography(), content=content)
}
