package com.example.ui.screens

import android.graphics.DashPathEffect
import android.graphics.Paint
import com.example.ui.theme.springClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.DanskStiApp
import com.example.R
import com.example.data.model.UserCustomWaypointEntity
import com.example.ui.components.HapticFeedbackHelper
import com.example.ui.components.formatDanishKm
import com.example.ui.map.DanskStiMap
import com.example.ui.navigation.MapLayersOverlayManager
import com.example.ui.theme.CardShape
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.Spacing
import com.example.ui.theme.TabularBodyStyle
import com.example.ui.theme.TabularLabelStyle
import com.example.ui.viewmodel.ExploreViewModel
import com.example.util.GeoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.util.UUID

/**
 * Requirement E: Kort (onX-style map-first tab)
 * - Full-screen DanskStiMap with a search field on top and the map buttons on the right: Lag, Kompas, Min position.
 * - A floating tool row at the bottom: "Planlæg rute", "Gem punkt", "Mål afstand", "Offline-kort".
 * - Long-press sheet from Part 3-F (built into DanskStiMap).
 * - "Mål afstand": tap points to measure straight-line distance; shows total; clear button.
 */
@Composable
fun KortScreen(
    onOpenPlanner: (lat: Double?, lng: Double?, label: String?) -> Unit,
    onNavigateToPoint: (lat: Double, lng: Double, label: String) -> Unit = { lat, lng, label ->
        onOpenPlanner(lat, lng, label)
    },
    onOpenOfflineMaps: () -> Unit,
    onTrailClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = viewModel()
) {
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val isDark = DanskStiTheme.isDark
    val danskStiColors = DanskStiTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val placeSuggestions by viewModel.placeSuggestions.collectAsState()
    val groupedSearchResults by viewModel.groupedSearchResults.collectAsState()
    val allTrails by viewModel.allTrails.collectAsState()

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    // Distance measurement tool state ("Mål afstand")
    var isMeasuringDistance by remember { mutableStateOf(false) }
    val measurePoints = remember { mutableStateListOf<GeoPoint>() }
    var measureOverlaySignature by remember { mutableIntStateOf(0) }

    // "Gem punkt" quick dialog state
    var showSavePointDialog by remember { mutableStateOf(false) }
    var savePointName by remember { mutableStateOf("") }
    var savePointLat by remember { mutableStateOf<Double?>(null) }
    var savePointLng by remember { mutableStateOf<Double?>(null) }

    val defaultAreaName = stringResource(R.string.kort_default_area_name)
    var showAreaDownloadDialog by remember { mutableStateOf(false) }
    var showKortSos by remember { mutableStateOf(false) }
    var areaEnqueueInFlight by remember { mutableStateOf(false) }
    var areaDownloadName by remember { mutableStateOf(defaultAreaName) }
    var areaIncludeAerial by remember { mutableStateOf(false) }
    var areaIncludeTerrain by remember { mutableStateOf(false) }
    var areaEstimate by remember { mutableStateOf<com.example.util.OfflineEstimateResult?>(null) }
    var areaMinLat by remember { mutableStateOf(55.6) }
    var areaMaxLat by remember { mutableStateOf(55.7) }
    var areaMinLng by remember { mutableStateOf(12.5) }
    var areaMaxLng by remember { mutableStateOf(12.6) }

    androidx.compose.runtime.LaunchedEffect(showAreaDownloadDialog, areaIncludeAerial, areaIncludeTerrain, areaMinLat, areaMaxLat, areaMinLng, areaMaxLng) {
        if (showAreaDownloadDialog) {
            areaEstimate = com.example.util.OfflineDownloadManager.estimateAreaDownload(
                minLat = areaMinLat,
                maxLat = areaMaxLat,
                minLng = areaMinLng,
                maxLng = areaMaxLng,
                minZoom = 8,
                maxZoom = 16,
                includeAerial = areaIncludeAerial,
                includeTerrain = areaIncludeTerrain,
                context = context
            )
        }
    }

    // Compute total straight-line distance across measured points
    val totalMeasuredMeters = remember(measurePoints.size, measurePoints.toList()) {
        computeMeasuredDistanceMeters(measurePoints)
    }

    val matchingTrails = remember(searchQuery, allTrails) {
        if (searchQuery.trim().length < 2) {
            emptyList()
        } else {
            allTrails.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.region.contains(searchQuery, ignoreCase = true)
            }.take(3)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        DanskStiMap(
            modifier = Modifier.fillMaxSize(),
            mapTestTag = "kort_osmdroid_map",
            initialCenter = GeoPoint(56.0, 10.2),
            initialZoom = 8.0,
            appIsDark = isDark,
            controlsTopPadding = 16.dp,
            controlsEndPadding = 16.dp,
            attributionBottomPadding = 88.dp,
            scaleBarBottomOffsetDp = 116f,
            layersButtonTestTag = "kort_layers_button",
            compassButtonTestTag = "kort_compass_button",
            myLocationButtonTestTag = "kort_my_location_button",
            markedRouteTapsEnabled = !isMeasuringDistance,
            // 112 / SOS always visible as its own red button under the location button (UX batch 4)
            extraControls = {
                KortSosButton(onClick = { showKortSos = true }, testTag = "kort_tool_sos")
            },
            onMapReady = { mv -> mapViewRef = mv },
            onMapTap = { geoPoint ->
                if (isMeasuringDistance) {
                    HapticFeedbackHelper.performPinHapticTick(view, "measure_tap")
                    measurePoints.add(geoPoint)
                    true
                } else {
                    false
                }
            },
            onAddToRouteFromDropPin = { lat, lng, label ->
                HapticFeedbackHelper.performPinHapticTick(view, "drop_pin_add_to_route")
                onOpenPlanner(lat, lng, label)
            },
            onRouteHereFromDropPin = { lat, lng, label ->
                HapticFeedbackHelper.performPinHapticTick(view, "drop_pin_route_here")
                onNavigateToPoint(lat, lng, label)
            },
            onUseMarkedRouteInPlanner = { markedRoute ->
                coroutineScope.launch {
                    val res = viewModel.saveMarkedRouteAsTrail(markedRoute)
                    res.onSuccess { trail ->
                        onTrailClick(trail.id)
                    }
                }
            },
            updateOverlaysKey = Pair(isMeasuringDistance, measurePoints.toList()),
            onUpdateOverlays = { mapView, overlayManager, _ ->
                val pts = measurePoints.toList()
                val sig = pts.hashCode() * 31 + (if (isMeasuringDistance) 1 else 0)
                if (sig != measureOverlaySignature) {
                    measureOverlaySignature = sig
                    val density = mapView.context.resources.displayMetrics.density
                    val children = ArrayList<Overlay>()
                    if (pts.size >= 2) {
                        val casing = Polyline(mapView).apply {
                            setPoints(pts)
                            outlinePaint.color = danskStiColors.routeCasing.toArgb()
                            outlinePaint.strokeWidth = 6f * density
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.isAntiAlias = true
                        }
                        children.add(casing)

                        val measureLine = Polyline(mapView).apply {
                            setPoints(pts)
                            outlinePaint.color = danskStiColors.warning.toArgb()
                            outlinePaint.strokeWidth = 3.5f * density
                            outlinePaint.pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.isAntiAlias = true
                        }
                        children.add(measureLine)
                    }
                    pts.forEach { pt ->
                        val dot = Polygon(mapView).apply {
                            points = Polygon.pointsAsCircle(pt, 35.0)
                            fillPaint.color = danskStiColors.warning.toArgb()
                            outlinePaint.color = danskStiColors.routeCasing.toArgb()
                            outlinePaint.strokeWidth = 2f * density
                        }
                        children.add(dot)
                    }
                    overlayManager.updateFolderOverlay(MapLayersOverlayManager.KEY_ROUTE, children)
                }
            }
        ) { _, _ ->
            // Top search bar overlay (Requirement E) — padded on the right so it never overlaps map_controls_column
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .imePadding()
                    .padding(start = Spacing.s4, end = 76.dp, top = Spacing.s3, bottom = Spacing.s3)
            ) {
                Surface(
                    shape = com.example.ui.theme.PillShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 52.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.s4),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.s2))
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.map_search_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kort_search_input")
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.setSearchQuery("") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("kort_clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                com.example.ui.components.FirstTimeTip(
                    tipId = com.example.ui.components.TipIds.KORT_LAYERS,
                    text = stringResource(R.string.tip_kort_layers),
                    visibleWhen = searchQuery.isBlank() && !isMeasuringDistance,
                    // Polish P5: the tip shows the layers icon itself, so it is clear which button it means
                    icon = Icons.Rounded.Layers,
                    modifier = Modifier.padding(top = Spacing.s2)
                )

                // Grouped search dropdown: Mine ruter og vandreruter; Shelters og fri teltning; Steder
                if (searchQuery.trim().length >= 2 && !groupedSearchResults.isEmpty) {
                    Spacer(modifier = Modifier.height(Spacing.s2))
                    com.example.ui.components.GroupedPlaceSearchDropdown(
                        groupedResults = groupedSearchResults,
                        onSelectRouteOrTrail = { item ->
                            viewModel.setSearchQuery("")
                            if (item.isCustomRoute && item.customRouteId != null) {
                                onTrailClick("route_${item.customRouteId}")
                            } else if (item.trailId != null) {
                                onTrailClick(item.trailId)
                            }
                        },
                        onRouteHere = { lat, lng, name ->
                            viewModel.setSearchQuery("")
                            onNavigateToPoint(lat, lng, name)
                        },
                        onAddAsPoint = { lat, lng, name ->
                            viewModel.setSearchQuery("")
                            onOpenPlanner(lat, lng, name)
                        },
                        onShowOnMap = { lat, lng, _ ->
                            viewModel.setSearchQuery("")
                            mapViewRef?.controller?.animateTo(
                                GeoPoint(lat, lng),
                                13.5,
                                600L
                            )
                        }
                    )
                }
            }

            // Bottom area: Distance measurement banner (when active) + Floating tool row (Requirement E)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = Spacing.s3, vertical = Spacing.s3),
                verticalArrangement = Arrangement.spacedBy(Spacing.s2)
            ) {
                if (isMeasuringDistance) {
                    Card(
                        shape = CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass)
                        ),
                        border = BorderStroke(1.5.dp, danskStiColors.warning),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kort_measure_panel")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.s3),
                            verticalArrangement = Arrangement.spacedBy(Spacing.s2)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val distanceText = if (totalMeasuredMeters >= 1000.0) {
                                        "Samlet afstand: ${formatDanishKm(totalMeasuredMeters / 1000.0, 2)} km"
                                    } else {
                                        "Samlet afstand: ${totalMeasuredMeters.toInt()} m"
                                    }
                                    Text(
                                        text = distanceText,
                                        style = TabularBodyStyle.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("kort_measure_total_text")
                                    )
                                    Text(
                                        text = if (measurePoints.isEmpty()) {
                                            stringResource(R.string.map_measure_instruction)
                                        } else {
                                            "${measurePoints.size} ${if (measurePoints.size == 1) "punkt" else "punkter"} valgt"
                                        },
                                        style = TabularLabelStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                                    androidx.compose.material3.FilledTonalButton(
                                        onClick = {
                                            HapticFeedbackHelper.performPinHapticTick(view, "measure_add_center")
                                            val center = mapViewRef?.mapCenter
                                            if (center != null && (center.latitude != 0.0 || center.longitude != 0.0)) {
                                                measurePoints.add(GeoPoint(center.latitude, center.longitude))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .sizeIn(minHeight = 48.dp)
                                            .testTag("kort_measure_add_point_button")
                                    ) {
                                        Text(stringResource(R.string.ui_kortscreen_punkt_56), style = MaterialTheme.typography.labelMedium)
                                    }

                                    Button(
                                        onClick = { measurePoints.clear() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .sizeIn(minHeight = 48.dp)
                                            .testTag("kort_measure_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteSweep,
                                            contentDescription = stringResource(R.string.map_measure_clear),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.map_measure_clear),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating tool row at the bottom: "Planlæg rute", "Gem punkt", "Mål afstand", "Offline-kort"
                // Polish P2: four equal tools that always fit – icon over a short label, no scrolling
                Surface(
                    shape = com.example.ui.theme.ToolTrayShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kort_floating_tool_row")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KortFloatingToolButton(
                                icon = Icons.Rounded.Route,
                                label = stringResource(R.string.map_tool_short_plan),
                                description = stringResource(R.string.map_tool_plan_route),
                                isSelected = false,
                                onClick = com.example.ui.components.hapticClick { onOpenPlanner(null, null, null) },
                                testTag = "kort_tool_plan_route"
                            )

                            KortFloatingToolButton(
                                icon = Icons.Rounded.AddLocationAlt,
                                label = stringResource(R.string.map_tool_short_save),
                                description = stringResource(R.string.map_tool_save_point),
                                isSelected = showSavePointDialog,
                                onClick = {
                                    HapticFeedbackHelper.performPinHapticTick(view, "save_point_tool")
                                    val center = mapViewRef?.mapCenter
                                    if (center != null && (center.latitude != 0.0 || center.longitude != 0.0)) {
                                        savePointLat = center.latitude
                                        savePointLng = center.longitude
                                        savePointName = ""
                                        showSavePointDialog = true
                                    }
                                },
                                testTag = "kort_tool_save_point"
                            )

                            KortFloatingToolButton(
                                icon = Icons.Rounded.Straighten,
                                label = stringResource(R.string.map_tool_short_measure),
                                description = stringResource(R.string.map_tool_measure_distance),
                                isSelected = isMeasuringDistance,
                                onClick = com.example.ui.components.hapticClick {
                                    isMeasuringDistance = !isMeasuringDistance
                                },
                                testTag = "kort_tool_measure_distance"
                            )

                            KortFloatingToolButton(
                                icon = Icons.Rounded.CloudDownload,
                                label = stringResource(R.string.map_tool_short_offline),
                                description = stringResource(R.string.map_tool_offline_maps),
                                isSelected = showAreaDownloadDialog,
                                onClick = com.example.ui.components.hapticClick {
                                    val bbox = mapViewRef?.boundingBox
                                    if (bbox != null && bbox.latSouth != bbox.latNorth) {
                                        areaMinLat = minOf(bbox.latSouth, bbox.latNorth)
                                        areaMaxLat = maxOf(bbox.latSouth, bbox.latNorth)
                                        areaMinLng = minOf(bbox.lonWest, bbox.lonEast)
                                        areaMaxLng = maxOf(bbox.lonWest, bbox.lonEast)
                                    } else {
                                        val center = mapViewRef?.mapCenter
                                        val cLat = center?.latitude?.takeIf { it != 0.0 } ?: 56.0
                                        val cLng = center?.longitude?.takeIf { it != 0.0 } ?: 10.2
                                        areaMinLat = cLat - 0.04
                                        areaMaxLat = cLat + 0.04
                                        areaMinLng = cLng - 0.06
                                        areaMaxLng = cLng + 0.06
                                    }
                                    areaDownloadName = defaultAreaName
                                    showAreaDownloadDialog = true
                                },
                                testTag = "kort_tool_offline_maps"
                            )
                        }

                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 88.dp)
        )
    }

    // "Hent dette område" dialog (Part C2)
    if (showKortSos) {
        KortSosSheet(onDismiss = { showKortSos = false })
    }

    if (showAreaDownloadDialog) {
        val est = areaEstimate
        AlertDialog(
            onDismissRequest = { showAreaDownloadDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.offline_download_this_area),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                    OutlinedTextField(
                        value = areaDownloadName,
                        onValueChange = { areaDownloadName = it },
                        label = { Text(stringResource(R.string.save_point_name_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kort_area_download_name_input")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { areaIncludeAerial = !areaIncludeAerial }
                            .testTag("kort_area_include_aerial_checkbox")
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = areaIncludeAerial,
                            onCheckedChange = com.example.ui.components.hapticToggle { areaIncludeAerial = it }
                        )
                        Text(
                            text = stringResource(R.string.offline_layer_aerial),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { areaIncludeTerrain = !areaIncludeTerrain }
                            .testTag("kort_area_include_terrain_checkbox")
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = areaIncludeTerrain,
                            onCheckedChange = com.example.ui.components.hapticToggle { areaIncludeTerrain = it }
                        )
                        Text(
                            text = stringResource(R.string.offline_layer_terrain),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (est != null) {
                        if (est.isAllowed) {
                            Text(
                                text = "${est.tileCount} fliser · ca. ${com.example.util.OfflineDownloadManager.formatSizeMbDanish(est.estimatedSizeBytes)}",
                                style = TabularLabelStyle,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("kort_area_estimate_text")
                            )
                        } else {
                            Text(
                                text = est.refuseReason ?: stringResource(R.string.offline_area_too_large),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("kort_area_refuse_text")
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            showAreaDownloadDialog = false
                            onOpenOfflineMaps()
                        },
                        modifier = Modifier.testTag("kort_open_offline_manager_button")
                    ) {
                        Text(stringResource(R.string.ui_offlinetrailsscreen_offline_kort_ruter_80))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalName = areaDownloadName.trim().ifBlank { defaultAreaName }
                        val areaId = "area:${UUID.randomUUID()}"
                        val startedMsg = context.getString(R.string.offline_area_download_started_fmt, finalName)
                        // Free-space check, database row and WorkManager off the main thread (audit fix batch 4);
                        // the flag stops a quick second tap from starting the same area twice
                        if (areaEnqueueInFlight) return@Button
                        areaEnqueueInFlight = true
                        coroutineScope.launch {
                        val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.example.util.OfflineDownloadManager.enqueueDownload(
                            context = context,
                            trailId = areaId,
                            trailName = finalName,
                            corridorKm = 1.0,
                            requiredBytes = est?.estimatedSizeBytes ?: 0L,
                            includeAerial = areaIncludeAerial,
                            includeTerrain = areaIncludeTerrain,
                            areaMinLat = areaMinLat,
                            areaMaxLat = areaMaxLat,
                            areaMinLng = areaMinLng,
                            areaMaxLng = areaMaxLng
                        ) }
                        areaEnqueueInFlight = false
                        if (res.isAllowed) {
                            showAreaDownloadDialog = false
                            snackbarHostState.showSnackbar(startedMsg)
                        }
                        }
                    },
                    enabled = est?.isAllowed == true && !areaEnqueueInFlight,
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier.testTag("kort_area_download_confirm_button")
                ) {
                    Text(stringResource(R.string.offline_download_this_area))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAreaDownloadDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }

    // "Gem punkt" quick dialog
    val currentSaveLat = savePointLat
    val currentSaveLng = savePointLng
    if (showSavePointDialog && currentSaveLat != null && currentSaveLng != null) {
        AlertDialog(
            onDismissRequest = { showSavePointDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.map_tool_save_point),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                    Text(
                        text = String.format(
                            java.util.Locale.US,
                            "Koordinater: %.5f, %.5f",
                            currentSaveLat,
                            currentSaveLng
                        ),
                        style = TabularLabelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = savePointName,
                        onValueChange = { savePointName = it },
                        label = { Text(stringResource(R.string.save_point_name_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kort_save_point_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Polish P3/P4: a confirm haptic and translated texts
                        val finalName = savePointName.trim().ifBlank { context.getString(R.string.drop_pin_default_saved_name) }
                        val savedNote = context.getString(R.string.kort_save_point_note)
                        val savedMsg = context.getString(R.string.kort_save_point_saved_fmt, finalName)
                        showSavePointDialog = false
                        HapticFeedbackHelper.perform(view, com.example.ui.components.HapticKind.CONFIRM, "save_custom_waypoint")
                        coroutineScope.launch(Dispatchers.IO) {
                            val app = context.applicationContext as DanskStiApp
                            app.database.danskStiDao().insertUserCustomWaypoint(
                                UserCustomWaypointEntity(
                                    id = "wp_${UUID.randomUUID()}",
                                    name = finalName,
                                    note = savedNote,
                                    lat = currentSaveLat,
                                    lng = currentSaveLng,
                                    createdAt = System.currentTimeMillis()
                                )
                            )
                        }
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(savedMsg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier.testTag("kort_save_point_confirm_button")
                ) {
                    Text(stringResource(R.string.btn_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePointDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}

fun computeMeasuredDistanceMeters(points: List<GeoPoint>): Double {
    if (points.size < 2) return 0.0
    var sum = 0.0
    for (i in 0 until points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]
        sum += GeoUtils.haversineMeters(p1.latitude, p1.longitude, p2.latitude, p2.longitude)
    }
    return sum
}

/** 112 / SOS: a small red button that is always visible on Kort (UX batch 4). */
@Composable
private fun KortSosButton(onClick: () -> Unit, testTag: String) {
    androidx.compose.material3.SmallFloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
        shape = CircleShape,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Icon(imageVector = Icons.Rounded.Sos, contentDescription = stringResource(R.string.map_tool_sos))
    }
}

@Composable
private fun RowScope.KortFloatingToolButton(
    icon: ImageVector,
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor by androidx.compose.animation.animateColorAsState(
        if (isSelected) colorScheme.secondary else colorScheme.surfaceContainerHighest,
        com.example.ui.theme.Motion.micro(), label = "kort_tool_bg"
    )
    val contentColor = if (isSelected) colorScheme.onSecondary else colorScheme.onSurface

    Surface(
        shape = com.example.ui.theme.CardShape,
        color = containerColor,
        border = BorderStroke(
            1.dp,
            if (isSelected) colorScheme.secondary else colorScheme.outlineVariant
        ),
        modifier = Modifier
            .weight(1f)
            .sizeIn(minHeight = 56.dp)
            .clip(com.example.ui.theme.CardShape)
            .springClickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                role = androidx.compose.ui.semantics.Role.Button
                selected = isSelected
            }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) colorScheme.onSecondary else colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
