package com.hirup.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Global visual density scale so the Figma 390pt design renders at comfortable,
 * native Android proportions on real high-DPI phones without altering any
 * card proportions, fixed heights, or text wrapping.
 */
const val HIRUP_UI_SCALE = 0.82f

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
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity) {
        Density(
            density = baseDensity.density * HIRUP_UI_SCALE,
            fontScale = baseDensity.fontScale
        )
    }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = HirupLightColors,
            typography = HirupTypography,
            content = content
        )
    }
}
