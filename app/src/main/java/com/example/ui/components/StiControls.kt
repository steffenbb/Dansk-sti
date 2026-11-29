package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Alpha
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.Motion
import com.example.ui.theme.PillShape

/**
 * Style batch S3: the app's shared controls, so each kind of element looks the same everywhere.
 * Rule: choices (filters, groups) are tinted green when selected; on/off tools are solid forest green.
 */
object StiChips {
    /** Off: the surface with a soft outline. On: soft green, no outline. */
    @Composable
    fun colors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    @Composable
    fun border(selected: Boolean): BorderStroke = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        selectedBorderColor = Color.Transparent,
        borderWidth = 1.dp,
        selectedBorderWidth = 0.dp
    )
}

/** One option of a [StiSegmentedControl]. */
data class StiSegment(
    val label: String,
    val icon: ImageVector? = null,
    val testTag: String,
    val contentDescription: String? = null
)

/**
 * A two- or three-way switch with a thumb that slides to the selected option (Udforsk's Liste/Kort,
 * the planner's Kig/Tegn). [floating] = over the map: glass track with a shadow.
 */
@Composable
fun StiSegmentedControl(
    segments: List<StiSegment>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    floating: Boolean = false,
    segmentMinHeight: Dp = 40.dp
) {
    val density = LocalDensity.current
    val haptics = rememberHaptics()
    val lefts = remember(segments.size) { mutableStateListOf<Dp>().apply { repeat(segments.size) { add(0.dp) } } }
    val widths = remember(segments.size) { mutableStateListOf<Dp>().apply { repeat(segments.size) { add(0.dp) } } }
    val thumbX by animateDpAsState(lefts.getOrElse(selectedIndex) { 0.dp }, Motion.enter(), label = "segment_thumb_x")
    val thumbW by animateDpAsState(widths.getOrElse(selectedIndex) { 0.dp }, Motion.enter(), label = "segment_thumb_w")
    Surface(
        shape = PillShape,
        color = if (floating) MaterialTheme.colorScheme.surface.copy(alpha = Alpha.Glass) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = if (floating) 4.dp else 0.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(4.dp)) {
            if (widths.getOrElse(selectedIndex) { 0.dp } > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbX)
                        .width(thumbW)
                        .height(segmentMinHeight)
                        .clip(PillShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                segments.forEachIndexed { index, seg ->
                    val selected = index == selectedIndex
                    val content by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        Motion.micro(), label = "segment_content"
                    )
                    Row(
                        modifier = Modifier
                            .heightIn(min = segmentMinHeight)
                            .clip(PillShape)
                            .clickable { if (!selected) { haptics(HapticKind.TICK); onSelect(index) } }
                            .onGloballyPositioned { c ->
                                with(density) {
                                    lefts[index] = c.boundsInParentCompat().toDp()
                                    widths[index] = c.size.width.toDp()
                                }
                            }
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                                seg.contentDescription?.let { contentDescription = it }
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag(seg.testTag),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        seg.icon?.let {
                            Icon(it, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(seg.label, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.layout.LayoutCoordinates.boundsInParentCompat(): Float =
    parentLayoutCoordinates?.let { parent -> parent.localPositionOf(this, androidx.compose.ui.geometry.Offset.Zero).x } ?: 0f

/** Tones for [StiNotice] and [StiBadge]. */
enum class StiTone { INFO, TIP, WARNING, ERROR }

@Composable
private fun toneColors(tone: StiTone): Pair<Color, Color> = when (tone) {
    StiTone.INFO -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    StiTone.TIP -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    StiTone.WARNING -> DanskStiTheme.colors.warning.copy(alpha = 0.22f) to MaterialTheme.colorScheme.onSurface
    StiTone.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
}

/**
 * One notice for tips, offline state and errors: a tinted rounded block with an icon, the text and
 * an optional action on the right.
 */
@Composable
fun StiNotice(
    tone: StiTone,
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val (container, content) = toneColors(tone)
    Surface(
        shape = com.example.ui.theme.TileShape,
        color = container,
        contentColor = content,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = if (action != null) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp)
            )
            action?.invoke()
        }
    }
}

/** A small status pill ("Offline", "Online rute"). */
@Composable
fun StiBadge(text: String, tone: StiTone, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val (container, content) = toneColors(tone)
    Surface(shape = PillShape, color = container, contentColor = content, modifier = modifier) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            icon?.let {
                Icon(it, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Style batch S4: switches show a check in the thumb when on. */
@Composable
fun switchThumbIcon(checked: Boolean): (@Composable () -> Unit)? = if (checked) {
    {
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier.size(androidx.compose.material3.SwitchDefaults.IconSize)
        )
    }
} else null
