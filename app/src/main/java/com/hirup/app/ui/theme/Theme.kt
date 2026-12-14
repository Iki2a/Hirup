package com.hirup.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HirupLightColors = lightColorScheme(
    primary = ColorBrand,
    onPrimary = ColorOnBrand,
    primaryContainer = ColorBrandSoft,
    onPrimaryContainer = ColorInk,
    secondary = ColorAccent,
    onSecondary = ColorOnBrand,
    background = BgBottom,
    onBackground = ColorInk,
    surface = GlassWhitePure,
    onSurface = ColorInk,
    surfaceVariant = BgTop,
    onSurfaceVariant = ColorInk2,
    outline = ColorInk3
)

@Composable
fun HirupTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HirupLightColors,
        typography = HirupTypography,
        content = content
    )
}
