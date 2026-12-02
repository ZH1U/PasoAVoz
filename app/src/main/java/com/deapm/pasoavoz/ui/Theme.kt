package com.deapm.pasoavoz.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Blue = Color(0xFF2F5BBF)
val Ink = Color(0xFF1B2140)   // texto sobre tarjetas pastel

private val Light = lightColorScheme(
    primary = Blue, onPrimary = Color.White,
    background = Color(0xFFF6F7FB), surface = Color.White,
    onBackground = Ink, onSurface = Ink
)
private val Dark = darkColorScheme(
    primary = Color(0xFF7C9BFF), onPrimary = Color(0xFF0E1530),
    background = Color(0xFF12141C), surface = Color(0xFF1E2230),
    onBackground = Color(0xFFEDEFF7), onSurface = Color(0xFFEDEFF7)
)

@Composable
fun PasoAVozTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
