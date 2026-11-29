package com.example.ui.theme

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Polish P2: fades a horizontally scrolling row out at the edge(s) it can still scroll towards,
 * so a cut-off chip reads as "there is more" instead of as a layout bug.
 */
fun Modifier.horizontalFadingEdges(scrollState: ScrollState, fadeWidth: Dp = 28.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val fade = fadeWidth.toPx().coerceAtMost(size.width / 3f)
        if (scrollState.value > 0) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = fade),
                size = size.copy(width = fade),
                blendMode = BlendMode.DstIn
            )
        }
        if (scrollState.value < scrollState.maxValue) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - fade, endX = size.width),
                topLeft = Offset(size.width - fade, 0f),
                size = size.copy(width = fade),
                blendMode = BlendMode.DstIn
            )
        }
    }

/**
 * Polish P2: lets a horizontal carousel inside a padded list run to the screen edges (pass the
 * list's side padding); give the carousel the same amount as its own content padding.
 */
fun Modifier.bleedHorizontally(bleed: Dp): Modifier = layout { measurable, constraints ->
    val px = bleed.roundToPx()
    val wider = constraints.copy(
        minWidth = constraints.minWidth + 2 * px,
        maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 * px else constraints.maxWidth
    )
    val placeable = measurable.measure(wider)
    val width = (placeable.width - 2 * px).coerceAtLeast(0)
    layout(width, placeable.height) { placeable.place(-px, 0) }
}

/** Polish P4: marks a screen or section title as a heading, so TalkBack users can jump between sections. */
fun Modifier.stiHeading(): Modifier = this.semantics { heading() }
