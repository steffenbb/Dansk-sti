package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.TurnSharpLeft
import androidx.compose.material.icons.rounded.TurnSharpRight
import androidx.compose.material.icons.rounded.TurnSlightLeft
import androidx.compose.material.icons.rounded.TurnSlightRight
import androidx.compose.material.icons.rounded.UTurnLeft
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TurnCue
import com.example.service.NavigationLiveState
import com.example.ui.components.formatDanishKm
import com.example.ui.theme.AnimatedBanner
import com.example.ui.theme.slideInOnChange
import com.example.ui.theme.CardShape
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.TabularBodyStyle
import com.example.ui.viewmodel.NavigationMapMode
import com.example.util.routing.TurnCueGenerator
import kotlin.math.roundToInt

@Composable
fun NavigationTopCueAndAlertsStack(
    activeCueWithin500m: Pair<TurnCue, Double>?,
    cueBannerPrimaryText: String,
    topCardHeadline: String,
    liveState: NavigationLiveState,
    deviceHeadingDegrees: Float?,
    mapMode: NavigationMapMode,
    routeBackErrorMessage: String?,
    isGpsWeakOrStale: Boolean,
    gpsStaleMinutes: Int,
    isDaylightWarningVisible: Boolean,
    distanceRemainingToday: Double,
    sunsetTime: String,
    isLocationPermissionMissing: Boolean,
    onBack: () -> Unit,
    onRerouteBack: () -> Unit,
    onTakeDetour: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier,
    corridorPoisErrorMessage: String? = null,
    onRetryCorridorPois: () -> Unit = {},
    militaryAreaBanner: String? = null,
    onDismissMilitaryAreaBanner: () -> Unit = {}
) {
    val danskStiColors = DanskStiTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val isImmediateTurn = activeCueWithin500m != null &&
            activeCueWithin500m.second <= TurnCueGenerator.CUE_FIRST_ALERT_METERS
        // UI audit batch 2: the card fades to green near a turn; a new cue slides up into place
        val cueCardColor by androidx.compose.animation.animateColorAsState(
            if (isImmediateTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
            com.example.ui.theme.Motion.enter(), label = "nav_cue_card"
        )
        Surface(
            shape = CardShape,
            color = cueCardColor,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nav_top_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = "$cueBannerPrimaryText. $topCardHeadline"
                    }
                    .testTag("nav_cue_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("nav_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = if (isImmediateTurn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = com.example.ui.theme.TileShape,
                        color = if (isImmediateTurn) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = com.example.ui.theme.Alpha.Tint)
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.slideInOnChange(activeCueWithin500m?.first?.direction)) {
                            TurnCueDirectionIcon(
                                cue = activeCueWithin500m?.first,
                                tint = if (isImmediateTurn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cueBannerPrimaryText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isImmediateTurn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .slideInOnChange(cueBannerPrimaryText)
                                .testTag("nav_cue_primary_text")
                        )
                        Text(
                            text = topCardHeadline,
                            style = TabularBodyStyle.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (isImmediateTurn) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("nav_top_headline_text")
                        )
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(visible = liveState.isOffTrailWarning && !liveState.isDetourMuted, enter = com.example.ui.theme.Motion.BannerEnter, exit = com.example.ui.theme.Motion.BannerExit) {
            val offMeters = liveState.offTrailDistanceMeters.roundToInt().coerceAtLeast(1)
            val effectiveHeading = deviceHeadingDegrees ?: liveState.deviceHeadingDegrees
            val (arrowRotationDeg, compassDirectionText) = remember(
                liveState.bearingToPointAhead,
                effectiveHeading,
                mapMode
            ) {
                computeOffRouteDirectionOrArrow(
                    bearingToPointAhead = liveState.bearingToPointAhead,
                    deviceHeadingDegrees = effectiveHeading,
                    mapMode = mapMode
                )
            }
            val offRouteSpeechText = if (arrowRotationDeg != null) {
                stringResource(R.string.nav_off_route_banner_format, offMeters)
            } else {
                stringResource(R.string.nav_off_route_banner_with_dir_format, offMeters, compassDirectionText)
            }
            Surface(
                shape = com.example.ui.theme.CardShape,
                color = danskStiColors.offRoute,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Assertive
                        contentDescription = offRouteSpeechText
                    }
                    .testTag("nav_off_route_banner")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (arrowRotationDeg != null) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.onError.copy(alpha = 0.2f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = stringResource(R.string.nav_direction_towards_route),
                                        tint = MaterialTheme.colorScheme.onError,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .rotate(arrowRotationDeg)
                                            .testTag("nav_off_route_arrow")
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.nav_off_route_banner_format, offMeters),
                                color = MaterialTheme.colorScheme.onError,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nav_off_route_text")
                            )
                        } else {
                            Surface(
                                shape = com.example.ui.theme.TileShape,
                                color = MaterialTheme.colorScheme.onError.copy(alpha = 0.22f),
                                modifier = Modifier.testTag("nav_off_route_direction_text")
                            ) {
                                Text(
                                    text = compassDirectionText,
                                    color = MaterialTheme.colorScheme.onError,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.nav_off_route_banner_with_dir_format,
                                    offMeters,
                                    compassDirectionText
                                ),
                                color = MaterialTheme.colorScheme.onError,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nav_off_route_text")
                            )
                        }
                    }
                    if (!routeBackErrorMessage.isNullOrBlank()) {
                        Text(
                            text = routeBackErrorMessage,
                            color = MaterialTheme.colorScheme.onError,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("nav_route_back_error_text")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = com.example.ui.components.hapticClick { onRerouteBack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onError,
                                contentColor = danskStiColors.offRoute
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("nav_reroute_back_button")
                        ) {
                            Text(
                                text = stringResource(R.string.nav_reroute_back),
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        OutlinedButton(
                            onClick = com.example.ui.components.hapticClick { onTakeDetour() },
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onError),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onError),
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("nav_take_detour_button")
                        ) {
                            Text(
                                text = stringResource(R.string.nav_taking_detour),
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(visible = isGpsWeakOrStale, enter = com.example.ui.theme.Motion.BannerEnter, exit = com.example.ui.theme.Motion.BannerExit) {
            Surface(
                shape = com.example.ui.theme.PillShape,
                color = com.example.ui.theme.DanskStiTheme.colors.warning.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("nav_gps_weak_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsOff,
                        contentDescription = null,
                        tint = com.example.ui.theme.DanskStiTheme.colors.onWarning,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.nav_gps_weak_minutes_format, gpsStaleMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = com.example.ui.theme.DanskStiTheme.colors.onWarning
                    )
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(visible = isDaylightWarningVisible, enter = com.example.ui.theme.Motion.BannerEnter, exit = com.example.ui.theme.Motion.BannerExit) {
            Surface(
                shape = com.example.ui.theme.TileShape,
                color = com.example.ui.theme.DanskStiTheme.colors.warning.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_daylight_warning_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = com.example.ui.theme.DanskStiTheme.colors.onWarning,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            R.string.nav_daylight_warning_format,
                            formatDanishKm(distanceRemainingToday, 1),
                            sunsetTime
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = com.example.ui.theme.DanskStiTheme.colors.onWarning
                    )
                }
            }
        }

        // Phase D5: once per area per trip, 2 km before a military area
        AnimatedBanner(militaryAreaBanner) { text ->
            Surface(
                shape = com.example.ui.theme.TileShape,
                color = danskStiColors.danger.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().clickable { onDismissMilitaryAreaBanner() }.testTag("nav_military_area_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onError, modifier = Modifier.size(20.dp))
                    Text(text = text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onError)
                }
            }
        }

        AnimatedBanner(liveState.privateForestSunsetWarning) { warningText ->
            Surface(
                shape = com.example.ui.theme.TileShape,
                color = com.example.ui.theme.DanskStiTheme.colors.warning.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, com.example.ui.theme.DanskStiTheme.colors.onWarning.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_sunset_warning_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = com.example.ui.theme.DanskStiTheme.colors.onWarning,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = warningText,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.DanskStiTheme.colors.onWarning
                        )
                        Text(
                            text = stringResource(R.string.nav_private_forest_hours_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.DanskStiTheme.colors.onWarning.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(visible = isLocationPermissionMissing, enter = com.example.ui.theme.Motion.BannerEnter, exit = com.example.ui.theme.Motion.BannerExit) {
            Surface(
                shape = com.example.ui.theme.CardShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, danskStiColors.warning),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_permission_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.location_permission_required_title),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = stringResource(R.string.location_permission_required_explanation),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRequestLocationPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("grant_location_permission_button")
                    ) {
                        Text(
                            text = stringResource(R.string.grant_location_permission_action),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedBanner(corridorPoisErrorMessage?.takeIf { it.isNotBlank() }) { corridorMessage ->
            Surface(
                onClick = onRetryCorridorPois,
                shape = com.example.ui.theme.TileShape,
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_corridor_pois_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = corridorMessage,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_corridor_pois_error_text")
                    )
                    androidx.compose.material3.FilledTonalButton(
                        onClick = onRetryCorridorPois,
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 36.dp)
                            .testTag("nav_corridor_pois_retry_button")
                    ) {
                        Text(
                            text = stringResource(R.string.nav_corridor_pois_retry_button),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TurnCueDirectionIcon(
    cue: TurnCue?,
    tint: Color
) {
    val icon = when (cue?.direction) {
        "LEFT" -> Icons.Rounded.TurnLeft
        "SLIGHT_LEFT" -> Icons.Rounded.TurnSlightLeft
        "SHARP_LEFT" -> Icons.Rounded.TurnSharpLeft
        "RIGHT" -> Icons.Rounded.TurnRight
        "SLIGHT_RIGHT" -> Icons.Rounded.TurnSlightRight
        "SHARP_RIGHT" -> Icons.Rounded.TurnSharpRight
        "UTURN" -> Icons.Rounded.UTurnLeft
        else -> Icons.AutoMirrored.Rounded.ArrowForward
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val desc = if (cue != null) {
        TurnCueGenerator.localizedInstructionForDirection(cue.direction, context, cue.instructionText)
    } else {
        stringResource(R.string.nav_next_on_route)
    }
    Icon(
        imageVector = icon,
        contentDescription = desc,
        tint = tint,
        modifier = Modifier
            .size(26.dp)
            .testTag("nav_cue_arrow_icon")
    )
}

/**
 * Remaps the rotation matrix from the rotation vector sensor using [android.hardware.SensorManager.remapCoordinateSystem]
 * according to the current display rotation (`ROTATION_0`, `ROTATION_90`, `ROTATION_180`, `ROTATION_270`)
 * and returns the compass azimuth in `[0, 360)`.
 */
fun computeRemappedCompassAzimuthDegrees(
    rotationVectorValues: FloatArray,
    displayRotation: Int
): Float? {
    if (rotationVectorValues.size < 3) return null
    val rotationMatrix = FloatArray(9)
    try {
        android.hardware.SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationVectorValues)
    } catch (_: Exception) {
        return null
    }
    return computeRemappedCompassAzimuthFromMatrix(rotationMatrix, displayRotation)
}

/**
 * Computes the remapped compass azimuth in `[0, 360)` from a 3x3 rotation matrix and display rotation
 * using [android.hardware.SensorManager.remapCoordinateSystem].
 */
fun computeRemappedCompassAzimuthFromMatrix(
    rotationMatrix: FloatArray,
    displayRotation: Int
): Float? {
    if (rotationMatrix.size < 9) return null
    val (axisX, axisY) = when (displayRotation) {
        android.view.Surface.ROTATION_90 ->
            android.hardware.SensorManager.AXIS_Y to android.hardware.SensorManager.AXIS_MINUS_X
        android.view.Surface.ROTATION_180 ->
            android.hardware.SensorManager.AXIS_MINUS_X to android.hardware.SensorManager.AXIS_MINUS_Y
        android.view.Surface.ROTATION_270 ->
            android.hardware.SensorManager.AXIS_MINUS_Y to android.hardware.SensorManager.AXIS_X
        else ->
            android.hardware.SensorManager.AXIS_X to android.hardware.SensorManager.AXIS_Y
    }
    val remappedMatrix = FloatArray(9)
    val remappedOk = android.hardware.SensorManager.remapCoordinateSystem(
        rotationMatrix,
        axisX,
        axisY,
        remappedMatrix
    )
    val matrixToUse = if (remappedOk) remappedMatrix else rotationMatrix
    val orientation = FloatArray(3)
    android.hardware.SensorManager.getOrientation(matrixToUse, orientation)
    val azimuthRad = orientation[0].toDouble()
    if (azimuthRad.isNaN()) return null
    return ((Math.toDegrees(azimuthRad).toFloat() % 360f) + 360f) % 360f
}

/**
 * Single heading source shared by the heading-up map and the off-route arrow:
 * - Uses the compass below 1.5 km/h or when there is no GPS course.
 * - Uses the GPS course otherwise (at >= 1.5 km/h with a valid GPS course).
 */
fun resolveNavigationHeadingDegrees(
    speedKmh: Double,
    gpsCourseDegrees: Float?,
    hasGpsCourse: Boolean,
    compassHeadingDegrees: Float?
): Float? {
    val validGpsCourse = hasGpsCourse && gpsCourseDegrees != null && !gpsCourseDegrees.isNaN()
    return if (speedKmh < 1.5 || !validGpsCourse) {
        compassHeadingDegrees?.takeIf { !it.isNaN() }?.let { ((it % 360f) + 360f) % 360f }
    } else {
        ((gpsCourseDegrees!! % 360f) + 360f) % 360f
    }
}

/**
 * Computes the off-route arrow rotation (or null if device heading is unavailable)
 * and the Danish compass direction text (e.g., "mod NØ").
 */
fun computeOffRouteDirectionOrArrow(
    bearingToPointAhead: Float,
    deviceHeadingDegrees: Float?,
    mapMode: NavigationMapMode
): Pair<Float?, String> {
    val normalizedBearing = ((bearingToPointAhead % 360f) + 360f) % 360f
    // Polish P4: compass points and "mod …" in the app's language (N/NE/E… in English)
    val compassLabels = (com.example.util.AppLocaleHelper.strOrNull(null, R.string.compass_points_csv) ?: "N,NØ,Ø,SØ,S,SV,V,NV").split(',')
    val sectorIndex = (((normalizedBearing + 22.5f) % 360f) / 45f).toInt().coerceIn(0, 7)
    val label = compassLabels.getOrElse(sectorIndex) { "" }
    val textDirection = com.example.util.AppLocaleHelper.strOrNull(null, R.string.nav_direction_mod_format, label) ?: "mod $label"
    if (deviceHeadingDegrees == null || deviceHeadingDegrees.isNaN()) {
        return null to textDirection
    }
    val arrowRotation = when (mapMode) {
        NavigationMapMode.FOLLOW_HEADING_UP -> ((normalizedBearing - deviceHeadingDegrees) % 360f + 360f) % 360f
        NavigationMapMode.FOLLOW_NORTH_UP, NavigationMapMode.OVERVIEW -> normalizedBearing
    }
    return arrowRotation to textDirection
}

fun updateKeepScreenOnWindowFlag(
    window: Window?,
    isNavigating: Boolean,
    keepScreenOnEnabled: Boolean
) {
    if (window == null) return
    if (isNavigating && keepScreenOnEnabled) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val params = window.attributes
        if (params != null && params.screenBrightness != WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) {
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = params
        }
    }
}

fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
internal fun ObserveCompassSensorHeading(
    context: Context,
    activity: Activity?,
    onHeadingDegrees: (Float) -> Unit
) {
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(context, activity, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(android.hardware.Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                if (event?.sensor?.type == android.hardware.Sensor.TYPE_ROTATION_VECTOR && event.values != null) {
                    val displayRotation = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            activity?.display?.rotation
                                ?: (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation
                                ?: android.view.Surface.ROTATION_0
                        } else {
                            @Suppress("DEPRECATION")
                            (activity?.windowManager?.defaultDisplay?.rotation
                                ?: (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation
                                ?: android.view.Surface.ROTATION_0)
                        }
                    } catch (_: Exception) {
                        android.view.Surface.ROTATION_0
                    }
                    val azimuthDeg = computeRemappedCompassAzimuthDegrees(event.values, displayRotation)
                    if (azimuthDeg != null) {
                        onHeadingDegrees(azimuthDeg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }
        // Only while the screen is visible (audit fix batch 2): the sensor used to keep running in the
        // pocket with the screen off for the whole hike.
        var registered = false
        fun register() {
            if (registered || rotationSensor == null) return
            registered = runCatching {
                sensorManager.registerListener(listener, rotationSensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
            }.getOrDefault(false)
        }
        fun unregister() {
            if (!registered) return
            runCatching { sensorManager?.unregisterListener(listener) }
            registered = false
        }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> register()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> unregister()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) register()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }
}


