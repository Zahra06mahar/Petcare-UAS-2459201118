package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PetCareLightColorScheme = lightColorScheme(
    primary = PeachPrimary,
    onPrimary = PureWhite,
    primaryContainer = PeachLight,
    onPrimaryContainer = PeachPrimaryDark,
    secondary = TealAccent,
    onSecondary = PureWhite,
    secondaryContainer = TealAccentBg,
    onSecondaryContainer = TealAccent,
    tertiary = StatusGreen,
    onTertiary = PureWhite,
    tertiaryContainer = StatusGreenBg,
    onTertiaryContainer = StatusGreen,
    background = WarmCream,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = PeachSurfaceContainer,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = WarmChipBg,
    error = StatusRed,
    onError = PureWhite,
    errorContainer = StatusRedBg,
    onErrorContainer = StatusRed
)

private val ColorOutlineDark = androidx.compose.ui.graphics.Color(0xFF4B3D38)

private val PetCareDarkColorScheme = darkColorScheme(
    primary = PeachPrimary,
    onPrimary = TextPrimary,
    primaryContainer = PeachPrimaryDark,
    onPrimaryContainer = PeachLight,
    secondary = PeachSoft,
    onSecondary = TextPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = PeachLight,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = ColorOutlineDark,
    error = StatusRed,
    onError = PureWhite
)

val PetCareShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PetCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PetCareDarkColorScheme else PetCareLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PetCareTypography,
        shapes = PetCareShapes,
        content = content
    )
}
