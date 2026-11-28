package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Text with an action button: side by side when there is room, stacked (button under the text,
 * right-aligned) on narrow phones or with large text (UX batch 1). Side by side, the text column
 * became a few characters wide at 130 % text on a 360 dp phone and broke words.
 */
@Composable
fun AdaptiveActionRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
    action: @Composable () -> Unit
) {
    BoxWithConstraints(modifier) {
        val fontScale = LocalDensity.current.fontScale
        val stack = maxWidth / fontScale < STACK_BELOW_DP.dp
        if (stack) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { action() }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) { content() }
                Spacer(modifier = Modifier.width(12.dp))
                action()
            }
        }
    }
}

/** Available width (in dp at 100 % text) below which the button goes under the text. */
const val STACK_BELOW_DP = 330
