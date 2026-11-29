package com.example.ui.screens.planner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.components.HapticKind
import com.example.ui.components.rememberHaptics

/** Polish P3: a felt "no" when a leg or the trail route fails (taps on the map already tick). */
@Composable
internal fun PlannerFailureHaptics(failedLegCount: Int, trailRouteFailed: Boolean) {
    val haptics = rememberHaptics()
    var lastFailedLegCount by remember { mutableIntStateOf(failedLegCount) }
    LaunchedEffect(failedLegCount) {
        if (failedLegCount > lastFailedLegCount) haptics(HapticKind.REJECT, "leg_failed")
        lastFailedLegCount = failedLegCount
    }
    LaunchedEffect(trailRouteFailed) {
        if (trailRouteFailed) haptics(HapticKind.REJECT, "trail_route_failed")
    }
}
