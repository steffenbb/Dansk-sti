package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Requirement A:
// - Shapes: cards 16 dp, sheets 28 dp top corners, map buttons 48 dp circles with shadow
// - Spacing on a 4 dp grid, minimum touch target 48 dp
// Style batch S3: one shape scale – 8 badges · 12 inputs and tiles · 20 cards · 28 sheets and
// dialogs · pill for buttons, chips, segmented controls and search fields.
val PillShape = RoundedCornerShape(percent = 50)

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = PillShape,                     // chips (Material's chip shape is shapes.small)
    medium = RoundedCornerShape(20.dp),    // cards
    large = RoundedCornerShape(28.dp),     // sheets
    extraLarge = RoundedCornerShape(28.dp) // dialogs
)

val CardShape = RoundedCornerShape(20.dp)
/** Polish P2: a tray around [CardShape] tools with 6 dp padding, so the corners stay concentric. */
val ToolTrayShape = RoundedCornerShape(26.dp)
val ChipShape = RoundedCornerShape(8.dp)   // badges, small labels, inner rows
val TileShape = RoundedCornerShape(12.dp)  // inner tiles, list rows, inputs
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val SheetTopShape = SheetShape
val ButtonShape = PillShape
val MapButtonShape = CircleShape
val MapButtonSize = 48.dp
val MapButtonShadowElevation = 6.dp
val MinTouchTargetSize = 48.dp

object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    // 4 dp grid step aliases
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 20.dp
    val s6 = 24.dp
    val s8 = 32.dp
}
