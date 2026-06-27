package com.example.utdpmipadang.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PMI_Red,
    onPrimary = PMI_White,

    secondary = PMI_RedDark,
    onSecondary = PMI_White,

    background = PMI_White,
    onBackground = TextPrimary,

    surface = PMI_White,
    onSurface = TextPrimary
)

@Composable
fun UTDPMIPADANGTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
