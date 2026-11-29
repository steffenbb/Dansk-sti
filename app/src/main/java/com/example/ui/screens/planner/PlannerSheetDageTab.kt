package com.example.ui.screens.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NightShelter
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SupplyGapType
import com.example.data.model.SupplyGapWarning
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.PlannerDaySummary
import com.example.ui.viewmodel.RouteBuilderState
import com.example.util.AppLocaleHelper
import com.example.util.access.RouteAccessWarning

@Composable
internal fun PlannerDageTabContent(
    uiState: RouteBuilderState,
    onDayCardClicked: (PlannerDaySummary) -> Unit,
    onReplaceOvernight: (String) -> Unit,
    onDeleteWaypoint: (String) -> Unit,
    onZoomToCoordinate: (Double, Double) -> Unit,
    onRerouteAroundWarning: (RouteAccessWarning) -> Unit
) {
    val context = LocalContext.current
    val locale = AppLocaleHelper.getCurrentLocale(context)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val dayCount = uiState.daySummaries.size
        val dayCountLabel = if (dayCount == 1) {
            stringResource(R.string.day_singular)
        } else {
            stringResource(R.string.day_plural)
        }
        Text(
            text = stringResource(R.string.planner_day_plan_header_format, dayCount, dayCountLabel),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = String.format(
                locale,
                stringResource(R.string.planner_day_target_pace_format),
                uiState.dailyTargetKm.toInt(),
                uiState.paceKmh
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (uiState.daySummaries.isEmpty()) {
        Text(
            text = stringResource(R.string.planner_add_two_points_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.daySummaries.forEach { day ->
                PlannerDaySummaryCard(
                    day = day,
                    isSelected = uiState.selectedDayNumber == day.dayNumber,
                    showNightWeather = true,
                    onCardClicked = { onDayCardClicked(day) },
                    onReplaceOvernight = onReplaceOvernight,
                    onDeleteOvernight = onDeleteWaypoint,
                    onZoomToEnd = { wpId ->
                        val wp = uiState.waypoints.find { it.id == wpId }
                        if (wp != null) {
                            onZoomToCoordinate(wp.lat, wp.lng)
                        } else {
                            onDayCardClicked(day)
                        }
                    }
                )
            }
        }
    }

    if (uiState.supplyGapWarnings.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            uiState.supplyGapWarnings.forEach { warning ->
                SupplyGapWarningCard(
                    warning = warning,
                    onZoomToDetour = {
                        val dLat = warning.detourLat
                        val dLng = warning.detourLng
                        if (dLat != null && dLng != null) {
                            onZoomToCoordinate(dLat, dLng)
                        }
                    }
                )
            }
        }
    }

    if (uiState.accessWarnings.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            uiState.accessWarnings.forEach { warning ->
                AccessWarningCard(
                    warning = warning,
                    onZoomTo = {
                        onZoomToCoordinate(warning.location.lat, warning.location.lng)
                    },
                    onRerouteAround = {
                        onRerouteAroundWarning(warning)
                    }
                )
            }
        }
    }
}

@Composable
fun PlannerDaySummaryCard(
    day: PlannerDaySummary,
    showNightWeather: Boolean,
    onReplaceOvernight: (String) -> Unit,
    onDeleteOvernight: (String) -> Unit,
    onZoomToEnd: (String) -> Unit,
    isSelected: Boolean = false,
    onCardClicked: () -> Unit = {}
) {
    val context = LocalContext.current
    val locale = AppLocaleHelper.getCurrentLocale(context)
    val dsColors = DanskStiTheme.colors
    Card(
        shape = com.example.ui.theme.TileShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = com.example.ui.theme.Alpha.Tint)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = when {
                isSelected -> MaterialTheme.colorScheme.primary
                day.warnings.isNotEmpty() || day.arrivesAfterSunset -> dsColors.warning.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClicked)
            .testTag("planner_day_card_${day.dayNumber}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val safeDistKm = if (day.distanceKm.isFinite()) day.distanceKm else 0.0
                Text(
                    text = String.format(
                        locale,
                        stringResource(R.string.planner_day_card_header_format),
                        day.dayNumber,
                        safeDistKm,
                        day.ascentM
                    ),
                    style = MaterialTheme.typography.titleMedium.merge(com.example.ui.theme.TabularStatsTextStyle),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("day_card_header_${day.dayNumber}")
                )

                val totalMins = if (day.estimatedHours.isFinite() && day.estimatedHours >= 0.0) {
                    (day.estimatedHours * 60).toInt()
                } else {
                    0
                }
                val h = totalMins / 60
                val m = totalMins % 60
                Text(
                    text = if (h > 0) {
                        stringResource(R.string.planner_time_hours_mins_format, h, m)
                    } else {
                        stringResource(R.string.planner_time_mins_format, m)
                    },
                    style = MaterialTheme.typography.labelMedium.merge(com.example.ui.theme.TabularStatsTextStyle),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.ui_plannerbottomsheet_fmt_220, day.fromName, day.toName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (day.campExplanation.isNotBlank()) {
                Text(
                    text = day.campExplanation,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("day_card_explanation_${day.dayNumber}")
                )
            }

            if (day.overnightWaypointId != null) {
                val typeLabel = when (day.overnightType) {
                    "FRI_TELTNING" -> stringResource(R.string.overnight_type_fri_teltning)
                    "SHELTER" -> stringResource(R.string.overnight_type_shelter)
                    else -> stringResource(R.string.overnight_type_default)
                }
                val bookingLabel = if (day.bookingRequired) {
                    stringResource(R.string.overnight_booking_required)
                } else {
                    stringResource(R.string.overnight_free_use)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.ui_plannerbottomsheet_fmt_221, day.overnightName.ifBlank { day.toName }, typeLabel),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = dsColors.overnight,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = bookingLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (day.bookingRequired) dsColors.warning else MaterialTheme.colorScheme.primary
                    )
                }

                val detourKm = day.detourKm
                if (detourKm.isFinite() && detourKm > 0.01) {
                    Text(
                        text = String.format(
                            locale,
                            stringResource(R.string.planner_detour_format),
                            day.overnightName.ifBlank { day.toName },
                            detourKm,
                            day.detourAscentM
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = dsColors.overnight,
                        modifier = Modifier.testTag("day_card_detour_${day.dayNumber}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (day.arrivalTime.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.planner_arrival_time_format, day.arrivalTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.isAfterSunset) dsColors.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.isAfterSunset) FontWeight.Bold else FontWeight.Normal
                    )
                }
                if (day.sunsetTime.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.planner_sunset_time_format, day.sunsetTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showNightWeather && day.nightWeatherSummary.isNotBlank()) {
                Surface(
                    shape = com.example.ui.theme.ChipShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.planner_night_weather_format, day.nightWeatherSummary),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("day_card_weather_${day.dayNumber}")
                    )
                }
            }

            if (day.warnings.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    day.warnings.forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = dsColors.warning.copy(alpha = com.example.ui.theme.Alpha.Tint),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = dsColors.overnight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = w,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // UI audit batch 3: the day's facts in one compact block, one small icon per line (warnings stay above, unchanged)
            val hasFacts = day.windLine != null || day.tideLine != null || day.uvLine != null || day.foodStops.isNotEmpty() || day.highlights.isNotEmpty()
            if (hasFacts) {
            Surface(
                shape = com.example.ui.theme.ChipShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
            val factTint = MaterialTheme.colorScheme.onSurfaceVariant
            // Phase D7: wind relative to the walking direction, and UV for that date (only when data exists)
            day.windLine?.let {
                com.example.ui.components.IconFactLine(Icons.Default.Air, factTint) { Text(text = it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("day_card_wind_${day.dayNumber}")) }
            }
            day.tideLine?.let {
                com.example.ui.components.IconFactLine(Icons.Default.Waves, factTint) { Text(text = it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("day_card_tide_${day.dayNumber}")) }
            }
            day.uvLine?.let {
                com.example.ui.components.IconFactLine(Icons.Default.WbSunny, dsColors.warning) { Text(text = it, style = MaterialTheme.typography.labelSmall, color = dsColors.warning,
                    modifier = Modifier.testTag("day_card_uv_${day.dayNumber}")) }
            }

            // Phase C7: food stops with arrival time and open state, and highlights on the day's stretch
            if (day.foodStops.isNotEmpty()) {
                val appLocale = com.example.ui.components.rememberAppLocale()
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.testTag("day_card_food_${day.dayNumber}")
                ) {
                    com.example.ui.components.IconFactLine(Icons.Default.Restaurant, factTint) { Text(
                        text = stringResource(R.string.planner_food_stops_label),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    ) }
                    day.foodStops.forEach { stop ->
                        Text(
                            text = stringResource(
                                R.string.planner_food_stop_fmt,
                                stop.name,
                                String.format(appLocale, "%.1f", stop.km),
                                stop.etaText,
                                stop.statusText
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (day.highlights.isNotEmpty()) {
                com.example.ui.components.IconFactLine(Icons.Default.Star, factTint) { Text(
                    text = stringResource(R.string.planner_highlights_fmt, day.highlights.joinToString(", ")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("day_card_highlights_${day.dayNumber}")
                ) }
            }
            }
            }
            }

            if (day.overnightWaypointId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onReplaceOvernight(day.overnightWaypointId) },
                        shape = com.example.ui.theme.ChipShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("btn_day_replace_overnight_${day.dayNumber}")
                    ) {
                        Icon(Icons.Default.NightShelter, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.planner_replace_overnight),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onZoomToEnd(day.overnightWaypointId) },
                        shape = com.example.ui.theme.ChipShape,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 36.dp)
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(stringResource(R.string.planner_btn_show), style = MaterialTheme.typography.labelSmall)
                    }

                    TextButton(
                        onClick = { onDeleteOvernight(day.overnightWaypointId) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("btn_day_delete_overnight_${day.dayNumber}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(stringResource(R.string.planner_btn_remove), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AccessWarningCard(
    warning: RouteAccessWarning,
    onZoomTo: () -> Unit,
    onRerouteAround: () -> Unit
) {
    val warningColor = DanskStiTheme.colors.warning
    Card(
        shape = com.example.ui.theme.TileShape,
        colors = CardDefaults.cardColors(containerColor = warningColor.copy(alpha = com.example.ui.theme.Alpha.Tint)),
        border = BorderStroke(1.dp, warningColor.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("access_warning_card_${warning.type.name}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = warningColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = warning.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = warning.message,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onZoomTo,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .heightIn(min = 28.dp)
                        .testTag("btn_warning_zoom_${warning.id}")
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.planner_btn_show), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                if (warning.canRerouteAround) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = onRerouteAround,
                        colors = ButtonDefaults.buttonColors(containerColor = warningColor),
                        shape = com.example.ui.theme.ChipShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 28.dp)
                            .testTag("btn_warning_reroute_${warning.id}")
                    ) {
                        Icon(Icons.Default.AltRoute, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.planner_btn_reroute_around),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SupplyGapWarningCard(
    warning: SupplyGapWarning,
    onZoomToDetour: () -> Unit
) {
    val dsColors = DanskStiTheme.colors
    Card(
        shape = com.example.ui.theme.TileShape,
        colors = CardDefaults.cardColors(containerColor = dsColors.warning.copy(alpha = com.example.ui.theme.Alpha.Tint)),
        border = BorderStroke(1.dp, dsColors.overnight.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("supply_gap_warning_${warning.type.name}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (warning.type == SupplyGapType.WATER) Icons.Default.WaterDrop else Icons.Default.Place,
                    contentDescription = null,
                    tint = dsColors.overnight,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = warning.displayTitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            warning.detourOptionText?.let { detour ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detour,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (warning.detourLat != null && warning.detourLng != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onZoomToDetour,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .heightIn(min = 28.dp)
                            .testTag("btn_zoom_detour_${warning.type.name}")
                    ) {
                        Icon(
                            Icons.Default.ZoomIn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = dsColors.overnight
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.planner_show_detour_on_map),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = dsColors.overnight
                        )
                    }
                }
            }
        }
    }
}
