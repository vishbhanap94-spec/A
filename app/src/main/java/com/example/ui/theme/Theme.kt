package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NiViLightColorScheme = lightColorScheme(
    primary = DeepPlum,
    onPrimary = WarmCream,
    primaryContainer = LavenderMist,
    onPrimaryContainer = DeepPlumDark,
    secondary = Lavender,
    onSecondary = PlumInk,
    secondaryContainer = BlushMist,
    onSecondaryContainer = DeepPlumDark,
    tertiary = SageGreen,
    onTertiary = PlumInk,
    tertiaryContainer = SageMist,
    onTertiaryContainer = SageDeep,
    background = WarmCream,
    onBackground = PlumInk,
    surface = CreamSurface,
    onSurface = PlumInk,
    surfaceVariant = CreamElevated,
    onSurfaceVariant = PlumMuted,
    outline = CreamBorder,
    outlineVariant = LavenderMist,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseErrorContainer,
    onErrorContainer = RoseError
)

private val NiViDarkColorScheme = darkColorScheme(
    primary = Lavender,
    onPrimary = DeepPlumDark,
    primaryContainer = Color(0xFF4F2860),
    onPrimaryContainer = WarmCream,
    secondary = BlushPink,
    onSecondary = DeepPlumDark,
    secondaryContainer = Color(0xFF4C2E3A),
    onSecondaryContainer = BlushMist,
    tertiary = SageGreen,
    onTertiary = Color(0xFF1F2B1A),
    tertiaryContainer = Color(0xFF313F2B),
    onTertiaryContainer = SageMist,
    background = TwilightBackground,
    onBackground = TwilightText,
    surface = TwilightSurface,
    onSurface = TwilightText,
    surfaceVariant = TwilightSurfaceHigh,
    onSurfaceVariant = TwilightMuted,
    outline = TwilightBorder,
    outlineVariant = Color(0xFF392644),
    error = BlushPink,
    onError = DeepPlumDark,
    errorContainer = Color(0xFF542530),
    onErrorContainer = BlushMist
)

val NiViShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NiViTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) {
        NiViDarkColorScheme
    } else {
        NiViLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NiViTypography,
        shapes = NiViShapes,
        content = content
    )
}
