package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

// Style batch S2: the app's own typeface and a real scale.
// Figtree (SIL Open Font License, bundled so it works offline; licence in assets/licenses).
// Each Material role has its own size; nothing is smaller than 12 sp so text stays readable
// outdoors. Tabular figures only where digits line up (stats, distances, times): the
// Tabular* styles below.

val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold),
    Font(R.font.figtree_extrabold, FontWeight.ExtraBold)
)

const val TABULAR_FIGURES_FEATURE = "tnum"

private fun figtree(size: Int, line: Int, weight: FontWeight, tracking: TextUnit = 0.sp) = TextStyle(
    fontFamily = Figtree,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking
)

/** Screen titles ("Udforsk", "Mine ture"). */
val DisplayTextStyle = figtree(32, 38, FontWeight.ExtraBold, (-0.02).em)

/** Trail names, sheet titles. */
val TitleTextStyle = figtree(20, 26, FontWeight.Bold)

val BodyTextStyle = figtree(16, 24, FontWeight.Normal)

val BodySemiBoldTextStyle = figtree(16, 22, FontWeight.SemiBold)

val LabelTextStyle = figtree(13, 18, FontWeight.Medium)

/** Numbers in stats and rows: tabular figures so digits line up. */
val TabularStatsTextStyle = figtree(16, 22, FontWeight.SemiBold).copy(fontFeatureSettings = TABULAR_FIGURES_FEATURE)

val TabularBodyStyle = TabularStatsTextStyle
val TabularLabelStyle = LabelTextStyle.copy(fontFeatureSettings = TABULAR_FIGURES_FEATURE)

val Typography = Typography(
    displayLarge = DisplayTextStyle,                                        // 32 screen titles
    displayMedium = figtree(28, 34, FontWeight.ExtraBold, (-0.01).em),
    displaySmall = figtree(26, 32, FontWeight.Bold),
    headlineLarge = figtree(28, 34, FontWeight.Bold),
    headlineMedium = figtree(24, 30, FontWeight.Bold),
    headlineSmall = figtree(22, 28, FontWeight.Bold),
    titleLarge = TitleTextStyle,                                            // 20 section headers, sheet titles
    titleMedium = figtree(17, 24, FontWeight.SemiBold),                     // card titles
    titleSmall = figtree(15, 20, FontWeight.SemiBold),
    bodyLarge = BodyTextStyle,                                              // 16 running text
    bodyMedium = figtree(15, 22, FontWeight.Normal),
    bodySmall = figtree(13, 18, FontWeight.Normal),                         // secondary text
    labelLarge = figtree(14, 20, FontWeight.SemiBold, 0.01.em),             // buttons
    labelMedium = LabelTextStyle,                                           // 13 chips, captions
    labelSmall = figtree(12, 16, FontWeight.Medium, 0.02.em)                // badges, units
)
