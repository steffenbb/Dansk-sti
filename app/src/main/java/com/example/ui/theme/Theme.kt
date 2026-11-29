package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DanskStiColors(
    val warning: Color,
    val danger: Color,
    val success: Color,
    val plannedRoute: Color,
    val walkedRoute: Color,
    val routeCasing: Color,
    val water: Color,
    val offRoute: Color,
    val overnight: Color,
    /** Text and icons on [warning] (style batch S1). */
    val onWarning: Color = OnAmber,
    /** Text and icons on a dark scrim over a photo; white in both themes (style batch S1). */
    val onPhotoScrim: Color = OnPhotoScrim,
    /** Terracotta highlight from the icon (Lyng) for illustrations; never for errors (style batch S5). */
    val highlight: Color = HeatherClay
)

val LightDanskStiColors = DanskStiColors(
    warning = AccentAmber,
    danger = ErrorRed,
    success = ForestGreenPrimary,
    plannedRoute = Color(0xFF1E88E5),
    walkedRoute = Color(0xFF888888),
    routeCasing = Color(0xFFFFFFFF),
    water = Color(0xFFA3CDE3),
    offRoute = ErrorRed,
    overnight = Color(0xFFD84315)
)

val DarkDanskStiColors = DanskStiColors(
    warning = AccentAmberDark,
    danger = Color(0xFFEF5350),
    success = ForestGreenDarkPrimary,
    plannedRoute = Color(0xFF64B5F6),
    walkedRoute = Color(0xFF9E9E9E),
    routeCasing = Color(0xFF14181C),
    water = Color(0xFF1F4E6E),
    offRoute = Color(0xFFEF5350),
    overnight = Color(0xFFFF8A65),
    highlight = HeatherClayDark
)

val LocalDanskStiColors = staticCompositionLocalOf { LightDanskStiColors }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

object DanskStiTheme {
    val colors: DanskStiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDanskStiColors.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsDarkTheme.current

    val windowSizeClass: WindowSizeClass
        @Composable
        @ReadOnlyComposable
        get() = currentWindowSizeClass()
}

// Style batch S1: every Material 3 role is set, so no component falls back to the default
// (purple-tinted) baseline. secondary = selected/active (deep forest green), amber is
// DanskStiColors.warning only, tertiary = fjord blue.
val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = SurfaceLight,
    primaryContainer = ForestGreenContainerLight,
    onPrimaryContainer = ForestGreenOnContainerLight,
    inversePrimary = ForestGreenDarkSecondary,
    secondary = ForestGreenDark,
    onSecondary = SurfaceLight,
    secondaryContainer = LichenContainerLight,
    onSecondaryContainer = ForestGreenOnContainerLight,
    tertiary = NordicBlue,
    onTertiary = SurfaceLight,
    tertiaryContainer = FjordContainerLight,
    onTertiaryContainer = Color(0xFF0B2A40),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceTint = ForestGreenPrimary,
    inverseSurface = Color(0xFF27312B),
    inverseOnSurface = Color(0xFFEEF3EE),
    error = ErrorRed,
    onError = SurfaceLight,
    errorContainer = AlertRedContainer,
    onErrorContainer = Color(0xFF8C1D18),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    scrim = Color(0xFF000000),
    surfaceBright = SurfaceLight,
    surfaceDim = SurfaceDimLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

val DarkColorScheme = darkColorScheme(
    primary = ForestGreenDarkPrimary,
    onPrimary = ForestGreenOnDarkPrimary,
    primaryContainer = ForestGreenDarkContainer,
    onPrimaryContainer = ForestGreenOnDarkContainer,
    inversePrimary = ForestGreenPrimary,
    secondary = ForestGreenDarkSecondary,
    onSecondary = ForestGreenOnDarkPrimary,
    secondaryContainer = LichenContainerDark,
    onSecondaryContainer = ForestGreenOnDarkContainer,
    tertiary = NordicSky,
    onTertiary = Color(0xFF07263B),
    tertiaryContainer = FjordContainerDark,
    onTertiaryContainer = Color(0xFFD6E8F5),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = ForestGreenDarkPrimary,
    inverseSurface = TextPrimaryDark,
    inverseOnSurface = Color(0xFF1B241F),
    error = ErrorRedDark,
    onError = OnErrorDark,
    errorContainer = Color(0xFF491212),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    scrim = Color(0xFF000000),
    surfaceBright = SurfaceBrightDark,
    surfaceDim = BackgroundDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)

@Composable
fun DanskStiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val stiColors = if (darkTheme) DarkDanskStiColors else LightDanskStiColors

    CompositionLocalProvider(
        LocalDanskStiColors provides stiColors,
        LocalIsDarkTheme provides darkTheme,
        LocalWindowSizeClass provides windowSizeClass
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    content: @Composable () -> Unit
) {
    DanskStiTheme(darkTheme = darkTheme, windowSizeClass = windowSizeClass, content = content)
}
