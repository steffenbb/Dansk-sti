package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Style batch S1: one palette for the app, the launcher icon and the splash screen.
// Brand greens from the icon (Skov #1B4332, Sti #2D6A4F, Eng #52B788), terracotta highlight
// (Lyng #E76F51), amber for warnings only (Rav), fjord blue for water and routes.
// Neutrals are tinted towards the green so nothing reads as a default grey.

// Brand
val ForestGreenPrimary = Color(0xFF2D6A4F)       // Sti – primary actions
val ForestGreenDark = Color(0xFF1B4332)          // Skov – selected tools, splash
val ForestGreenLight = Color(0xFF52B788)         // Eng – accents
val ForestGreenContainerLight = Color(0xFFD8F3DC)
val ForestGreenOnContainerLight = Color(0xFF0B2A1C)
val LichenContainerLight = Color(0xFFE3EFE6)     // soft tint for tips and secondary surfaces

val ForestGreenDarkPrimary = Color(0xFF74C69D)
val ForestGreenOnDarkPrimary = Color(0xFF0B2A1C)
val ForestGreenDarkContainer = Color(0xFF1F4A35)
val ForestGreenOnDarkContainer = Color(0xFFD8F3DC)
val ForestGreenDarkSecondary = Color(0xFF95D5B2)
val LichenContainerDark = Color(0xFF24392D)

val HeatherClay = Color(0xFFE76F51)              // Lyng – highlights (not errors)
val HeatherClayDark = Color(0xFFF4A261)

// Surfaces, light (green-neutral ladder)
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF1F5F0)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFAFCF9)
val SurfaceContainerLight = Color(0xFFF3F6F2)
val SurfaceContainerHighLight = Color(0xFFEDF1EC)
val SurfaceContainerHighestLight = Color(0xFFE6EBE5)
val SurfaceVariantLight = SurfaceContainerHighestLight
val SurfaceDimLight = Color(0xFFDCE2DB)

// Surfaces, dark
val BackgroundDark = Color(0xFF0E1411)
val SurfaceDark = Color(0xFF161F1A)
val SurfaceContainerLowestDark = Color(0xFF0A0F0C)
val SurfaceContainerLowDark = Color(0xFF141C17)
val SurfaceContainerDark = Color(0xFF18211C)
val SurfaceContainerHighDark = Color(0xFF1F2924)
val SurfaceContainerHighestDark = Color(0xFF29342E)
val SurfaceVariantDark = SurfaceContainerHighestDark
val SurfaceBrightDark = Color(0xFF343F39)

// Text (at least 4.5:1 on their surfaces)
val TextPrimaryLight = Color(0xFF14201A)
val TextSecondaryLight = Color(0xFF424A45)
val TextPrimaryDark = Color(0xFFE3EAE4)
val TextSecondaryDark = Color(0xFFB5C0B9)

// Lines
val OutlineLight = Color(0xFFC2CBC4)
val OutlineVariantLight = Color(0xFFDCE3DD)
val OutlineDark = Color(0xFF5A665F)
val OutlineVariantDark = Color(0xFF2E3A33)

// Semantic
val AccentAmber = Color(0xFFE9A23B)              // Rav – warnings only
val AccentAmberDark = Color(0xFFF0B45C)
val OnAmber = Color(0xFF2A1A00)
val ErrorRed = Color(0xFFC62828)
val ErrorRedDark = Color(0xFFF2857C)
val OnErrorDark = Color(0xFF3B0907)
val AlertRedContainer = Color(0xFFFFEBEE)
val NordicBlue = Color(0xFF2F6690)               // Fjord – water and routes
val NordicSky = Color(0xFF8EC5E8)
val FjordContainerLight = Color(0xFFD6E8F5)
val FjordContainerDark = Color(0xFF1B3A52)

// Photos: text and icons on a dark scrim over a photo, the same in both themes
val OnPhotoScrim = Color(0xFFFFFFFF)

// Waymark badge (Phase B): physical sign paint, intentionally the same in light and dark mode
val WaymarkSignWhite = Color(0xFFFFFFFF)
val WaymarkSignInk = Color(0xFF212121)

// Surface mix bar (Phase B): sand share
val SurfaceSandColor = Color(0xFFD7B377)

// Restricted-area colours, the same as the map's area outlines (UI audit batch 3: coloured edges in lists)
val RestrictedMilitaryColor = Color(0xFFD32F2F)
val RestrictedReserveColor = Color(0xFFF57C00)

/** Named transparency levels (style batch S1), instead of 33 ad-hoc values. */
object Alpha {
    /** Controls floating over the map: search, tool row, map buttons. */
    const val Glass = 0.94f
    /** Soft tinted backgrounds behind an icon or a status (primary, warning, success). */
    const val Tint = 0.14f
    /** Disabled content (Material's value). */
    const val Disabled = 0.38f
    /** Dark scrim behind text on photos. */
    const val Scrim = 0.55f
}
