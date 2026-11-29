package com.example.ui.screens.planner

import androidx.compose.runtime.getValue
import com.example.ui.theme.appearOnce
import androidx.compose.foundation.Canvas
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.PlannerMode
import com.example.ui.viewmodel.RouteAlternativeInfo
import com.example.ui.viewmodel.RouteBuilderState
import com.example.ui.viewmodel.SheetHeightState
import com.example.util.routing.LegGeometryData
import com.example.util.routing.LegMode
import com.example.util.routing.RouteMarkerHelper
import com.example.util.routing.RouteWaypoint
import com.example.util.routing.WaypointRole
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Crosshair placement: a "+" button shows a fixed crosshair in the map centre and a "Tilføj her" button;
 * it adds a point exactly at the centre (snapping as in 4). "Annuller" closes it.
 */
@Composable
fun CrosshairPlacementOverlay(
    isCrosshairMode: Boolean,
    onOpenCrosshair: () -> Unit,
    onConfirmHere: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crosshairCd = stringResource(R.string.planner_crosshair_open_cd)
    Box(modifier = modifier.fillMaxSize()) {
        if (!isCrosshairMode) {
            // "+" button to enter crosshair placement mode (placed on left side below search bar so it never overlaps right-side map controls)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 136.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onOpenCrosshair() }
                    .semantics { contentDescription = crosshairCd }
                    .testTag("open_crosshair_button"),
                // Style batch S5: the same glass look as every other map button
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = crosshairCd,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            val danskStiColors = DanskStiTheme.colors
            // Fixed crosshair in the exact map centre
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .testTag("map_center_crosshair")
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val ringRadius = 18.dp.toPx()
                val lineHalf = 28.dp.toPx()

                // Halo for contrast
                drawCircle(
                    color = danskStiColors.routeCasing,
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 4.dp.toPx())
                )
                drawLine(
                    color = danskStiColors.routeCasing,
                    start = Offset(cx - lineHalf, cy),
                    end = Offset(cx + lineHalf, cy),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = danskStiColors.routeCasing,
                    start = Offset(cx, cy - lineHalf),
                    end = Offset(cx, cy + lineHalf),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Inner precision crosshair
                drawCircle(
                    color = danskStiColors.plannedRoute,
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawLine(
                    color = danskStiColors.plannedRoute,
                    start = Offset(cx - lineHalf, cy),
                    end = Offset(cx + lineHalf, cy),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = danskStiColors.plannedRoute,
                    start = Offset(cx, cy - lineHalf),
                    end = Offset(cx, cy + lineHalf),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = danskStiColors.danger,
                    radius = 3.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }

            // "Tilføj her" and "Annuller" pill bar below the crosshair
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 128.dp)
                    .testTag("crosshair_actions_bar"),
                shape = com.example.ui.theme.PillShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConfirmHere,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("crosshair_add_here_button"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.planner_crosshair_add_here), fontWeight = FontWeight.Bold)
                    }

                    androidx.compose.material3.FilledTonalButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("crosshair_cancel_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                }
            }
        }
    }
}

/**
 * Pin selection: tapping a pin selects it (larger icon with ring, rest of the route at 60 % opacity)
 * and shows a slim action bar above the planner sheet:
 * Slet, Overnat her / Almindeligt punkt, Følg stier / Lige linje, Flyt til nærmeste sti, Navngiv.
 * Replace the modal waypoint sheet with this bar. Tapping empty map closes it.
 */
@Composable
fun PinSelectionActionBar(
    waypoint: RouteWaypoint,
    waypointIndex: Int,
    onDelete: () -> Unit,
    onToggleOvernight: () -> Unit,
    onToggleLegMode: () -> Unit,
    onSnapToNearestTrail: () -> Unit,
    onRenameClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOvernight = waypoint.role == WaypointRole.OVERNIGHT
    val isStraight = waypoint.legModeToNext == LegMode.STRAIGHT

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("pin_selection_action_bar"),
        shape = com.example.ui.theme.CardShape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val title = waypoint.name?.takeIf { it.isNotBlank() }
                    ?: "Punkt ${waypointIndex + 1}"
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pin_action_bar_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.planner_pin_bar_close_cd),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Slet
                AssistChip(
                    onClick = onDelete,
                    label = { Text(stringResource(R.string.btn_delete)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("pin_bar_delete")
                )

                // 2. Overnat her / Almindeligt punkt
                val overnightText = if (isOvernight) stringResource(R.string.planner_pin_bar_normal_point) else stringResource(R.string.planner_pin_bar_overnight_here)
                AssistChip(
                    onClick = onToggleOvernight,
                    label = { Text(overnightText) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.NightShelter,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("pin_bar_toggle_overnight")
                )

                // 3. Følg stier / Lige linje
                val legModeText = if (isStraight) stringResource(R.string.planner_leg_mode_follow_trails) else stringResource(R.string.planner_leg_mode_straight_line)
                AssistChip(
                    onClick = onToggleLegMode,
                    label = { Text(legModeText) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isStraight) Icons.Rounded.Route else Icons.Rounded.LinearScale,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("pin_bar_toggle_leg_mode")
                )

                // 4. Flyt til nærmeste sti
                AssistChip(
                    onClick = onSnapToNearestTrail,
                    label = { Text(stringResource(R.string.planner_pin_bar_snap_nearest_trail)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("pin_bar_snap_nearest_trail")
                )

                // 5. Navngiv
                AssistChip(
                    onClick = onRenameClick,
                    label = { Text(stringResource(R.string.planner_pin_bar_rename)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("pin_bar_rename")
                )
            }
        }
    }
}

/**
 * Tapping the route line selects that leg and shows a leg card:
 * length, ascent, mode (Følg stier / Lige linje), "Vis alternativer" (alternatives 1-3 for that leg only).
 */
@Composable
fun SelectedLegCard(
    legKey: String,
    legIndex: Int,
    leg: LegGeometryData?,
    fromWaypoint: RouteWaypoint,
    alternatives: List<RouteAlternativeInfo>,
    isFetchingAlternatives: Boolean,
    onToggleMode: () -> Unit,
    onFetchAlternatives: () -> Unit,
    onSelectAlternative: (RouteAlternativeInfo) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lengthKm = leg?.lengthKm ?: 0.0
    val ascentM = leg?.ascentM ?: 0.0
    val currentMode = leg?.legMode ?: fromWaypoint.legModeToNext
    val modeLabel = if (currentMode == LegMode.STRAIGHT) stringResource(R.string.planner_leg_mode_straight_line) else stringResource(R.string.planner_leg_mode_follow_trails)
    val toggleTargetLabel = if (currentMode == LegMode.STRAIGHT) stringResource(R.string.planner_leg_mode_follow_trails) else stringResource(R.string.planner_leg_mode_straight_line)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("selected_leg_card"),
        shape = com.example.ui.theme.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.planner_leg_card_title_format, legIndex + 1, modeLabel),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = String.format(Locale.GERMAN, "%.1f km · +%d m stigning", lengthKm, ascentM.roundToInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("selected_leg_card_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.planner_leg_card_close_cd),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.FilledTonalButton(
                    onClick = onToggleMode,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("leg_card_toggle_mode_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (currentMode == LegMode.STRAIGHT) Icons.Rounded.Route else Icons.Rounded.LinearScale,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(toggleTargetLabel, style = MaterialTheme.typography.bodySmall)
                }

                FilledTonalButton(
                    onClick = onFetchAlternatives,
                    enabled = !isFetchingAlternatives,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("leg_card_show_alternatives_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    if (isFetchingAlternatives) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.AltRoute,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.planner_leg_card_show_alternatives), style = MaterialTheme.typography.bodySmall)
                }
            }

            if (alternatives.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    alternatives.forEach { alt ->
                        FilterChip(
                            selected = false,
                border = com.example.ui.components.StiChips.border(false),
                colors = com.example.ui.components.StiChips.colors(),
                            onClick = com.example.ui.components.hapticClick { onSelectAlternative(alt) },
                            label = {
                                Text(
                                    String.format(
                                        Locale.GERMAN,
                                        "Alt %d: %.1f km (+%d m)",
                                        alt.index,
                                        alt.lengthKm,
                                        alt.ascentM.roundToInt()
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            modifier = Modifier.testTag("leg_alt_chip_${alt.index}")
                        )
                    }
                }
            }
        }
    }
}

/**
 * TalkBack: every pin and leg has a contentDescription like
 * "Punkt 3, overnatning, Shelter Skovbo, km 32,1".
 * Exposes accessible semantic nodes in the Compose tree for screen readers and UI tests.
 */
@Composable
fun TalkBackRouteSemanticsOverlay(
    uiState: RouteBuilderState,
    onSelectWaypoint: (String) -> Unit,
    onSelectLeg: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleWps = uiState.visibleWaypoints
    if (visibleWps.isEmpty()) return

    var runningKm = 0.0
    Box(modifier = modifier) {
        visibleWps.forEachIndexed { idx, wp ->
            if (idx > 0) {
                val prevWp = visibleWps[idx - 1]
                val legKey = "${prevWp.id}_to_${wp.id}"
                val leg = uiState.legs[legKey]
                val legKm = leg?.lengthKm ?: 0.0
                val legAsc = leg?.ascentM ?: 0.0
                val legMode = leg?.legMode ?: prevWp.legModeToNext
                val legDesc = RouteMarkerHelper.formatLegTalkBackDescription(
                    legIndex = idx - 1,
                    lengthKm = legKm,
                    ascentM = legAsc,
                    legMode = legMode
                )
                Box(
                    modifier = Modifier
                        .size(1.dp)
                        .semantics { contentDescription = legDesc }
                        .clickable { onSelectLeg(legKey) }
                        .testTag("talkback_leg_${idx - 1}")
                )
                runningKm += legKm
            }

            val pinKm = wp.trailKm ?: runningKm
            val pinDesc = RouteMarkerHelper.formatPinTalkBackDescription(
                index = idx,
                waypoint = wp,
                cumulativeKm = pinKm
            )
            Box(
                modifier = Modifier
                    .size(1.dp)
                    .semantics { contentDescription = pinDesc }
                    .clickable { onSelectWaypoint(wp.id) }
                    .testTag("talkback_pin_$idx")
            )
        }
    }
}

/**
 * First-run coach marks in the planner (3 tips: tap to add, drag a point, drag the middle of a leg),
 * one tip at a time in a card above the planner sheet (UX batch 2), stored as seen in DataStore.
 */
@Composable
fun PlannerCoachMarksOverlay(
    uiState: RouteBuilderState,
    onNextStep: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.showCoachMarks || uiState.waypoints.isNotEmpty() || uiState.mode != PlannerMode.FREE || uiState.sheetHeightState != SheetHeightState.PEEK) return

    val tips = listOf(
        stringResource(R.string.planner_coach_tip1_title) to stringResource(R.string.planner_coach_tip1_subtitle),
        stringResource(R.string.planner_coach_tip2_title) to stringResource(R.string.planner_coach_tip2_subtitle),
        stringResource(R.string.planner_coach_tip3_title) to stringResource(R.string.planner_coach_tip3_subtitle)
    )
    val stepIndex = uiState.coachMarkStep.coerceIn(0, tips.lastIndex)
    val coachIntroCd = stringResource(R.string.planner_coach_intro_cd)

    Card(
        shape = com.example.ui.theme.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .appearOnce()
            .semantics { contentDescription = coachIntroCd }
            .testTag("planner_coach_marks")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.planner_coach_header_format, stepIndex + 1),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("coach_marks_step_header")
                )
                // Progress dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tips.indices.forEach { idx ->
                        val dotColor by androidx.compose.animation.animateColorAsState(
                            targetValue = if (idx <= stepIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            animationSpec = com.example.ui.theme.Motion.micro(),
                            label = "coach_dot"
                        )
                        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = dotColor, modifier = Modifier.size(8.dp)) {}
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.animation.AnimatedContent(
                targetState = stepIndex,
                transitionSpec = {
                    (androidx.compose.animation.slideInHorizontally { it / 4 } + androidx.compose.animation.fadeIn()) togetherWith
                        androidx.compose.animation.fadeOut()
                },
                label = "coach_tip"
            ) { idx ->
                val (title, subtitle) = tips[idx]
                Column(modifier = Modifier.fillMaxWidth().testTag("coach_mark_tip_$idx")) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("coach_marks_dismiss_button")
                ) {
                    Text(stringResource(R.string.planner_coach_skip))
                }
                Button(
                    onClick = com.example.ui.components.hapticClick { onNextStep() },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("coach_marks_next_button")
                ) {
                    Text(
                        text = if (stepIndex < tips.lastIndex) stringResource(R.string.planner_coach_next_tip) else stringResource(R.string.planner_coach_start_planning),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
