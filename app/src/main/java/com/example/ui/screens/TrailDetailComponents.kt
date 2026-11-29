package com.example.ui.screens

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import com.example.ui.theme.bookmarkPop
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import com.example.ui.theme.springClickable
import com.example.ui.theme.revealOnce
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Cabin
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GeoPointDto
import com.example.data.remote.TrailWeatherInfo
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.OvernightSpotItem
import com.example.ui.viewmodel.PoiSpotItem
import java.util.Locale

@Composable
fun StatCardItem(
    label: String,
    value: String
) {
    Surface(
        shape = com.example.ui.theme.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = com.example.ui.theme.TabularBodyStyle.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoundActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    progressFraction: Float? = null,
    haptic: com.example.ui.components.HapticKind = com.example.ui.components.HapticKind.TICK,
    popWhen: Boolean? = null
) {
    // Polish P3: every round action is felt; [popWhen] gives the save button the bookmark pop
    val haptics = com.example.ui.components.rememberHaptics()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .springClickable(onClick = { haptics(haptic, testTag); onClick() })
            .semantics(mergeDescendants = true) { role = androidx.compose.ui.semantics.Role.Button }
            .padding(horizontal = 4.dp)
    ) {
        Surface(
            // Style batch S3: tonal round action (soft green fill, no outline or shadow)
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (progressFraction != null) {
                    androidx.compose.material3.CircularProgressIndicator(
                        progress = { progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTag}_progress"),
                        strokeWidth = 3.dp,
                        color = tint
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .then(if (popWhen != null) Modifier.bookmarkPop(popWhen) else Modifier)
                        .size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("${testTag}_label")
        )
    }
}

@Composable
fun TrailOfflineDownloadDialog(
    trailName: String,
    estimate: com.example.util.OfflineEstimateResult,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sizeStr = com.example.util.OfflineDownloadManager.formatSizeMbDanish(estimate.estimatedSizeBytes)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("trail_offline_confirm_dialog"),
        title = {
            Text(
                text = stringResource(R.string.trail_detail_action_download_offline),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.trail_offline_confirm_question_fmt, trailName, sizeStr, estimate.tileCount),
                modifier = Modifier.testTag("trail_offline_confirm_text")
            )
        },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_trail_offline_download_button")
            ) {
                Text(stringResource(R.string.trail_detail_action_download_offline))
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_trail_offline_download_button")
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun ElevationProfileCanvas(
    points: List<GeoPointDto>,
    gainM: Int,
    lossM: Int,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val warningColor = DanskStiTheme.colors.warning
    Card(
        shape = com.example.ui.theme.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stringResource(R.string.ui_traildetailscreen_m_stigning_208, gainM), style = MaterialTheme.typography.labelMedium, color = lineColor, fontWeight = FontWeight.SemiBold)
                Text(text = stringResource(R.string.ui_traildetailscreen_m_fald_209, lossM), style = MaterialTheme.typography.labelMedium, color = warningColor, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // UI audit batch 3: the planner's chart (gradient fill, min/max heights, finger scrub) instead of a plain line
            val chartPoints = androidx.compose.runtime.remember(points) { points.map { com.example.util.routing.RoutePoint3D(it.lat, it.lng, it.ele) } }
            com.example.ui.components.RouteElevationProfileChart(points = chartPoints)
        }
    }
}

@Composable
fun SurfaceMixBar(surfaceMix: Map<String, Int>) {
    if (surfaceMix.isEmpty()) {
        Text(
            text = stringResource(R.string.way_info_unknown_summary),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("trail_surface_unknown_text")
        )
        return
    }
    val stiPct = (surfaceMix["Sti"] ?: 0).coerceAtLeast(0)
    val grusPct = (surfaceMix["Grus"] ?: 0).coerceAtLeast(0)
    val asfaltPct = (surfaceMix["Asfalt"] ?: 0).coerceAtLeast(0)
    val sandPct = (surfaceMix["Sand"] ?: 0).coerceAtLeast(0)
    val ukendtPct = (surfaceMix["Ukendt"] ?: 0).coerceAtLeast(0)

    val validSti = if (stiPct > 0) stiPct.toFloat() else 0.001f
    val validGrus = if (grusPct > 0) grusPct.toFloat() else 0.001f
    val validAsfalt = if (asfaltPct > 0) asfaltPct.toFloat() else 0.001f
    val stiColor = MaterialTheme.colorScheme.primary
    val grusColor = DanskStiTheme.colors.warning
    val asfaltColor = MaterialTheme.colorScheme.outline
    val sandColor = com.example.ui.theme.SurfaceSandColor
    val ukendtColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(com.example.ui.theme.ChipShape)
                .revealOnce()
        ) {
            Box(
                modifier = Modifier
                    .weight(validSti)
                    .fillMaxHeight()
                    .background(stiColor)
            )
            Box(
                modifier = Modifier
                    .weight(validGrus)
                    .fillMaxHeight()
                    .background(grusColor)
            )
            Box(
                modifier = Modifier
                    .weight(validAsfalt)
                    .fillMaxHeight()
                    .background(asfaltColor)
            )
            if (sandPct > 0) {
                Box(
                    modifier = Modifier
                        .weight(sandPct.toFloat())
                        .fillMaxHeight()
                        .background(sandColor)
                )
            }
            if (ukendtPct > 0) {
                Box(
                    modifier = Modifier
                        .weight(ukendtPct.toFloat())
                        .fillMaxHeight()
                        .background(ukendtColor)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(stiColor, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.ui_traildetailscreen_sti_210, stiPct), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(grusColor, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.ui_traildetailscreen_grus_211, grusPct), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(asfaltColor, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.ui_traildetailscreen_asfalt_212, asfaltPct), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (sandPct > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(sandColor, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.trail_surface_sand_pct, sandPct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("trail_surface_sand_pct")
                    )
                }
            }
            if (ukendtPct > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(ukendtColor, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.trail_surface_ukendt_pct, ukendtPct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("trail_surface_ukendt_pct")
                    )
                }
            }
        }
    }
}

@Composable
fun OvernightSpotCard(spot: OvernightSpotItem) {
    val context = LocalContext.current
    val appLocale = com.example.ui.components.rememberAppLocale()
    val warningColor = DanskStiTheme.colors.warning
    Card(
        shape = com.example.ui.theme.TileShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (spot.type == "SHELTER") MaterialTheme.colorScheme.primary.copy(alpha = com.example.ui.theme.Alpha.Tint) else warningColor.copy(alpha = com.example.ui.theme.Alpha.Tint),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (spot.type == "SHELTER") Icons.Rounded.Cabin else Icons.Rounded.Forest,
                            contentDescription = null,
                            tint = if (spot.type == "SHELTER") MaterialTheme.colorScheme.primary else warningColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spot.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (spot.detourMeters > 50) stringResource(R.string.trail_detail_detour_m_fmt, spot.detourMeters.toInt()) else stringResource(R.string.trail_detail_directly_on_route),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val facilityChips = buildList {
                        if (spot.hasFireRing == true) add(com.example.ui.components.FacilityPill(Icons.Rounded.LocalFireDepartment, stringResource(R.string.trail_overnight_fac_firepit)))
                        if (spot.hasOwnTap == true) add(com.example.ui.components.FacilityPill(Icons.Rounded.WaterDrop, stringResource(R.string.trail_overnight_fac_tap)))
                        if (spot.hasOwnToilet == true) add(com.example.ui.components.FacilityPill(Icons.Rounded.Wc, stringResource(R.string.trail_overnight_fac_toilet)))
                        if (spot.hasShower == true) add(com.example.ui.components.FacilityPill(Icons.Rounded.Shower, stringResource(R.string.trail_overnight_fac_shower)))
                    }
                    if (facilityChips.isNotEmpty()) {
                        com.example.ui.components.FacilityPillRow(
                            pills = facilityChips,
                            modifier = Modifier.testTag("overnight_facilities_${spot.id}")
                        )
                    }
                    if (spot.bookingRequired) {
                        Text(
                            text = stringResource(R.string.ui_traildetailscreen_kr_ver_booking_213),
                            style = MaterialTheme.typography.labelMedium,
                            color = warningColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = com.example.ui.theme.ChipShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = stringResource(R.string.ui_traildetailscreen_km_214, String.format(appLocale, "%.1f", spot.kmOnRoute)),
                        style = com.example.ui.theme.TabularStatsTextStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (spot.bookingRequired) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.ui_traildetailscreen_tjek_ledighed_hos_udbyder_215),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )

                    val targetUrl = if (!spot.bookingUrl.isNullOrBlank()) {
                        spot.bookingUrl
                    } else {
                        "https://udinaturen.dk/soeg?q=${Uri.encode(spot.name)}"
                    }
                    val buttonLabel = if (!spot.bookingUrl.isNullOrBlank()) {
                        stringResource(R.string.trail_detail_open_booking)
                    } else {
                        stringResource(R.string.trail_detail_book_via_udinaturen)
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                com.example.ui.components.AppMessages.show(context.getString(R.string.error_no_app_to_open_link))
                            } catch (e: Exception) {
                                com.example.ui.components.AppMessages.show(context.getString(R.string.error_no_app_to_open_link))
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = warningColor),
                        border = BorderStroke(1.dp, warningColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("shelter_booking_button_${spot.id}")
                    ) {
                        Text(text = buttonLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PoiItemCard(
    poi: PoiSpotItem,
    onRouteHerTil: (() -> Unit)? = null
) {
    val appLocale = com.example.ui.components.rememberAppLocale()
    val icon = when (poi.type) {
        "water" -> Icons.Rounded.LocalDrink
        "toilet" -> Icons.Rounded.Wc
        "shop" -> Icons.Rounded.Storefront
        "station", "ferry", "bus_stop" -> Icons.Rounded.DirectionsTransit
        "cafe" -> Icons.Rounded.LocalCafe
        "water_likely" -> Icons.Rounded.WaterDrop
        "highlight", "beach", "picnic", "firepit" -> Icons.Rounded.Landscape
        "accommodation" -> Icons.Rounded.Hotel
        "aed", "pharmacy" -> Icons.Rounded.LocalPharmacy
        else -> Icons.Rounded.Place
    }
    val typeLabel = placeTypeLabel(poi)?.takeIf { !it.equals(poi.name, ignoreCase = true) }
    val openLine = openNowLine(poi)

    Card(
        shape = com.example.ui.theme.TileShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = poi.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (typeLabel != null) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (openLine != null) {
                    Text(
                        text = openLine,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("poi_open_now_${poi.id}")
                    )
                }
                if (poi.detourMeters > 50) {
                    Text(
                        text = stringResource(R.string.ui_traildetailscreen_m_afstikker_216, poi.detourMeters.toInt()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (poi.isPotentiallyClosed) {
                    Text(
                        text = stringResource(R.string.poi_seasonal_may_be_closed),
                        style = MaterialTheme.typography.labelSmall,
                        color = DanskStiTheme.colors.warning,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("poi_seasonal_closed_badge_${poi.id}")
                    )
                }
            }
            Text(
                text = stringResource(R.string.ui_traildetailscreen_km_214, String.format(appLocale, "%.1f", poi.kmOnRoute)),
                style = com.example.ui.theme.TabularStatsTextStyle,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (onRouteHerTil != null) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onRouteHerTil,
                    modifier = Modifier.size(32.dp).testTag("poi_route_here_${poi.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = stringResource(R.string.ui_droppinbottomsheet_rute_hertil_14),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherForecastCard(
    title: String,
    weather: TrailWeatherInfo?
) {
    val appLocale = com.example.ui.components.rememberAppLocale()
    Card(
        shape = com.example.ui.theme.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trail_weather_forecast_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (weather != null) {
                    val stale = weather.isStale()
                    val statusText = if (stale) {
                        stringResource(R.string.weather_updated_at_stale_fmt, weather.formatUpdatedClock())
                    } else {
                        stringResource(R.string.weather_updated_at_fmt, weather.formatUpdatedClock())
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stale) DanskStiTheme.colors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("trail_weather_updated_label")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (weather == null) {
                Text(
                    stringResource(R.string.ui_traildetailscreen_venter_p_vejrdata_217),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Thermostat,
                            contentDescription = null,
                            tint = DanskStiTheme.colors.warning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.ui_traildetailscreen_c_218, weather.tempC?.toInt() ?: "--"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.ui_traildetailscreen_mm_219, weather.precipitationMm ?: 0.0),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = weather.conditionDescription ?: stringResource(R.string.weather_cond_overcast),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TrailWeatherExtraLines(weather)

                if (weather.blocks24h.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.weather_next_24h_blocks_title),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trail_weather_24h_blocks"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weather.blocks24h.take(8).forEach { block ->
                            Surface(
                                shape = com.example.ui.theme.ChipShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = block.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${block.tempC.toInt()}°",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${String.format(appLocale, "%.1f", block.precipitationMm)}mm",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (block.precipitationMm >= 1.0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
