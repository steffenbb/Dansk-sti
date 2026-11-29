package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableFloatStateOf
import com.example.ui.navigation.trailSharedBounds
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.model.TrailSegmentDto
import com.example.data.model.TrailSegmentType
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.TrailViewModel
import com.example.util.GeoUtils
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Polyline

@Composable
fun TrailDetailScreen(
    trailId: String,
    viewModel: TrailViewModel = viewModel(),
    onBack: () -> Unit,
    onPlanTrip: (String) -> Unit,
    onStartNavigation: (Long) -> Unit,
    onOpenFullscreenMap: (String) -> Unit,
    onDownloadOffline: (String) -> Unit,
    onOpenRouteBuilder: (destLat: Double?, destLng: Double?, destName: String?) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    // UI audit batch 2: a reject haptic when a retry of the route download fails again
    val retryHaptics = com.example.ui.components.rememberHaptics()
    var retriedRoute by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val routeErrorForHaptics by viewModel.routeError.collectAsState()
    androidx.compose.runtime.LaunchedEffect(routeErrorForHaptics) {
        if (retriedRoute && routeErrorForHaptics != null) {
            retryHaptics(com.example.ui.components.HapticKind.REJECT, "route_retry_failed")
            retriedRoute = false
        }
    }
    val trail by viewModel.trail.collectAsState()
    val points by viewModel.trailPoints.collectAsState()
    val trailGeometry by viewModel.trailGeometry.collectAsState()
    val osmRelationTags by viewModel.osmRelationTags.collectAsState()
    val overnightSpots by viewModel.overnightSpots.collectAsState()
    val waterAndToilets by viewModel.waterAndToilets.collectAsState()
    val shops by viewModel.shops.collectAsState()
    val transports by viewModel.transports.collectAsState()
    val elevationGain by viewModel.elevationGain.collectAsState()
    val elevationLoss by viewModel.elevationLoss.collectAsState()
    val surfaceMix by viewModel.surfaceMix.collectAsState()
    val weatherStart by viewModel.weatherStart.collectAsState()
    val weatherEnd by viewModel.weatherEnd.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val routeError by viewModel.routeError.collectAsState()
    val isFetchingLiveRoute by viewModel.isFetchingLiveRoute.collectAsState()
    val isSyncingPois by viewModel.isSyncingPois.collectAsState()
    val longestGapWithoutWaterKm by viewModel.longestGapWithoutWaterKm.collectAsState()
    val longestGapWithoutOvernightKm by viewModel.longestGapWithoutOvernightKm.collectAsState()
    val downloadedTrail by viewModel.downloadedTrail.collectAsState()
    val createdNavigationPlanId by viewModel.createdNavigationPlanId.collectAsState()
    val downloadProgressMap by viewModel.downloadProgress.collectAsState()
    val activeDownloadProgress = downloadProgressMap[trailId]

    LaunchedEffect(createdNavigationPlanId) {
        val pid = createdNavigationPlanId
        if (pid != null) {
            viewModel.clearCreatedNavigationPlanId()
            onStartNavigation(pid)
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val isDark = DanskStiTheme.isDark

    LaunchedEffect(trailId) {
        viewModel.loadTrail(trailId)
    }

    BackHandler {
        onBack()
    }

    if (trail == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                com.example.ui.components.DelayedLoadingVisibility {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.ui_traildetailscreen_henter_ruteoplysninger_187), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = routeError ?: stringResource(R.string.trail_detail_not_found),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(stringResource(R.string.ui_traildetailscreen_g_tilbage_188))
                    }
                }
            }
        }
        return
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val settingsRepo = remember(context) { com.example.DanskStiApp.getSettingsRepository(context) }
    val settings by settingsRepo.settingsFlow.collectAsState(initial = remember(settingsRepo) { settingsRepo.currentSettingsSnapshot() })
    val t = trail!!
    // Measured length, or the bundled catalogue estimate ("ca.") before download (UX batch 1)
    val trailLength = remember(t) { com.example.data.repository.CatalogueLengths.lengthFor(t, context) }
    val totalKm = trailLength.km
    val estimatedDays = GeoUtils.estimateDays(totalKm, settings.dailyTargetKm)
    val isCircuit = remember(points) {
        if (points.isEmpty()) false else {
            GeoUtils.distanceMeters(points.first().lat, points.first().lng, points.last().lat, points.last().lng) < 800.0
        }
    }
    // Circuit vs A-to-B is only known from the route itself
    val routeType = when {
        points.isEmpty() -> stringResource(R.string.value_unknown_dash)
        isCircuit -> stringResource(R.string.trail_route_type_circuit)
        else -> stringResource(R.string.trail_route_type_point_to_point)
    }
    val windowSizeClass = DanskStiTheme.windowSizeClass

    val effectiveOsmTags = remember(osmRelationTags, trailGeometry) {
        if (osmRelationTags.isNotEmpty()) {
            osmRelationTags
        } else {
            trailGeometry?.osmTags ?: emptyMap()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        val useSideBySide = windowSizeClass.useSideBySideTrailDetail || maxWidth >= 600.dp || maxHeight < 480.dp

        // UX batch 5: the trail photo as the header when there is one (the map is a tap away), and a
        // header that collapses as the details scroll
        val heroPhoto by rememberTrailHeroPhoto(trailId)
        var showHeroPhoto by rememberSaveable(trailId) { mutableStateOf(true) }
        val heroVisible = heroPhoto != null && showHeroPhoto
        val headerDensity = androidx.compose.ui.platform.LocalDensity.current
        val headerMaxPx = with(headerDensity) { (maxHeight * 0.40f).toPx() }
        val headerMinPx = with(headerDensity) { 132.dp.toPx() }.coerceAtMost(headerMaxPx)
        var headerHeightPx by remember(trailId) { mutableFloatStateOf(Float.NaN) }
        val headerCollapse = remember(headerMinPx, headerMaxPx) {
            CollapsingHeaderConnection(
                minPx = { headerMinPx },
                maxPx = { headerMaxPx },
                height = { if (headerHeightPx.isNaN()) headerMaxPx else headerHeightPx },
                setHeight = { headerHeightPx = it }
            )
        }
        // The map buttons need room; hide them while the header is collapsed
        val headerHasRoomForButtons = useSideBySide || headerHeightPx.isNaN() || headerHeightPx >= with(headerDensity) { 220.dp.toPx() }

        val headerSegments: List<TrailSegmentDto> = remember(trailGeometry, points) {
            trailGeometry?.segments ?: if (points.isNotEmpty()) {
                listOf(TrailSegmentDto(type = TrailSegmentType.WALK, points = points))
            } else {
                emptyList()
            }
        }
        var lastHeaderRouteSig by remember(trailId) { mutableIntStateOf(0) }

        val mapSection: @Composable (Modifier) -> Unit = { mapBoxModifier ->
            Box(
                modifier = mapBoxModifier
                    .trailSharedBounds(com.example.ui.navigation.TrailSharedKeys.header(trailId))
                    .testTag("trail_detail_top_map_box")
            ) {
                com.example.ui.map.DanskStiMap(
                    modifier = Modifier.fillMaxSize(),
                    mapTestTag = "trail_detail_map",
                    isInteractive = true,
                    appIsDark = isDark,
                    controlsTopPadding = 16.dp,
                    controlsEndPadding = 16.dp,
                    layersButtonTestTag = "trail_detail_layers_button",
                    compassButtonTestTag = "trail_detail_compass_button",
                    myLocationButtonTestTag = "trail_detail_my_location_button",
                    markedRouteTapsEnabled = false,
                    showStandardButtons = headerHasRoomForButtons,
                    onMapTap = {
                        if (routeError == null || points.isNotEmpty()) {
                            onOpenFullscreenMap(trailId)
                            true
                        } else {
                            false
                        }
                    },
                    onAddToRouteFromDropPin = { lat, lng, label ->
                        onOpenRouteBuilder(lat, lng, label)
                    },
                    onRouteHereFromDropPin = { lat, lng, label ->
                        onOpenRouteBuilder(lat, lng, label)
                    },
                    updateOverlaysKey = headerSegments,
                    onUpdateOverlays = { mapView, overlayManager, isDarkMap ->
                        var sig = if (isDarkMap) 1231 else 1237
                        sig = 31 * sig + headerSegments.size
                        for (seg in headerSegments) {
                            sig = 31 * sig + seg.points.size
                        }
                        if (sig != lastHeaderRouteSig) {
                            lastHeaderRouteSig = sig
                            val density = mapView.context.resources.displayMetrics.density
                            val children = ArrayList<org.osmdroid.views.overlay.Overlay>()
                            val routeColor = if (isDarkMap) {
                                com.example.util.routing.RouteMarkerHelper.COLOR_PLANNED_ROUTE_DARK
                            } else {
                                com.example.util.routing.RouteMarkerHelper.COLOR_PLANNED_ROUTE_LIGHT
                            }
                            val casingColor = if (isDarkMap) {
                                com.example.util.routing.RouteMarkerHelper.COLOR_PLANNED_CASING_DARK
                            } else {
                                com.example.util.routing.RouteMarkerHelper.COLOR_PLANNED_CASING_LIGHT
                            }

                            for (seg in headerSegments) {
                                val geoPts = seg.points.map { GeoPoint(it.lat, it.lng) }
                                if (geoPts.size >= 2) {
                                    if (seg.type == TrailSegmentType.WALK) {
                                        val casing = Polyline(mapView).apply {
                                            setPoints(geoPts)
                                            outlinePaint.color = casingColor
                                            outlinePaint.strokeWidth = 7f * density
                                            outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                                            outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                                            outlinePaint.isAntiAlias = true
                                        }
                                        children.add(casing)
                                    }
                                    val polyline = Polyline(mapView).apply {
                                        setPoints(geoPts)
                                        outlinePaint.color = routeColor
                                        outlinePaint.strokeWidth = if (seg.type == TrailSegmentType.FERRY) 3.5f * density else 4.5f * density
                                        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                                        outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                                        if (seg.type == TrailSegmentType.FERRY) {
                                            outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(15f, 15f), 0f)
                                        }
                                    }
                                    children.add(polyline)
                                }
                            }
                            overlayManager.updateFolderOverlay(
                                com.example.ui.navigation.MapLayersOverlayManager.KEY_ROUTE,
                                children
                            )

                            val allSegmentPoints = headerSegments.flatMap { it.points }.filter { it.lat > 10.0 && it.lng > 0.0 }
                            if (allSegmentPoints.isNotEmpty()) {
                                val minLat = allSegmentPoints.minOf { it.lat }
                                val maxLat = allSegmentPoints.maxOf { it.lat }
                                val minLng = allSegmentPoints.minOf { it.lng }
                                val maxLng = allSegmentPoints.maxOf { it.lng }
                                val bbox = BoundingBox(
                                    (maxLat + 0.02).coerceAtMost(85.0),
                                    (maxLng + 0.02).coerceAtMost(180.0),
                                    (minLat - 0.02).coerceAtLeast(-85.0),
                                    (minLng - 0.02).coerceAtLeast(-180.0)
                                )
                                mapView.post {
                                    try {
                                        mapView.zoomToBoundingBox(bbox, false)
                                    } catch (_: Exception) {}
                                }
                            }
                        }
                    }
                )
                heroPhoto?.let { hero ->
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showHeroPhoto,
                        enter = androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut(),
                        modifier = Modifier.matchParentSize()
                    ) {
                        TrailHeroImage(hero, collapseFraction = {
                            if (headerHeightPx.isNaN() || headerMaxPx <= headerMinPx) 0f
                            else (headerMaxPx - headerHeightPx) / (headerMaxPx - headerMinPx)
                        })
                    }
                }

                if (isFetchingLiveRoute || (activeDownloadProgress != null && routeError == null)) {
                    Surface(
                        shape = com.example.ui.theme.CardShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                            .testTag("trail_download_progress_indicator")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        activeDownloadProgress == null -> {
                                            stringResource(R.string.ui_traildetailscreen_henter_live_rutedata_fra_ope_189)
                                        }
                                        activeDownloadProgress.isIndeterminate -> {
                                            activeDownloadProgress.message
                                        }
                                        else -> {
                                            stringResource(
                                                R.string.trail_download_progress_format,
                                                activeDownloadProgress.message,
                                                (activeDownloadProgress.fraction * 100).toInt().coerceIn(0, 100)
                                            )
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (activeDownloadProgress == null || activeDownloadProgress.isIndeterminate) {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .height(4.dp)
                                        .testTag("trail_download_linear_progress"),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            } else {
                                LinearProgressIndicator(
                                    progress = com.example.ui.theme.smoothProgress(activeDownloadProgress.fraction.coerceIn(0f, 1f)),
                                    modifier = Modifier
                                        .width(200.dp)
                                        .height(4.dp)
                                        .testTag("trail_download_linear_progress"),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                            androidx.compose.material3.TextButton(
                                onClick = { viewModel.cancelTrailDownload() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .testTag("btn_cancel_trail_download")
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_cancel),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // Polish P1: the banner fades out as the header collapses, so it never covers the top buttons
                val bannerCollapse = if (headerHeightPx.isNaN() || headerMaxPx <= headerMinPx) 0f
                    else ((headerMaxPx - headerHeightPx) / (headerMaxPx - headerMinPx)).coerceIn(0f, 1f)
                if (routeError != null && points.isEmpty() && !isLoading && !isFetchingLiveRoute && bannerCollapse < 0.5f) {
                    Surface(
                        shape = com.example.ui.theme.CardShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp)
                            .widthIn(max = 440.dp)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = 1f - bannerCollapse * 2f }
                            .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }
                            .testTag("trail_route_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.ui_traildetailscreen_kunne_ikke_hente_live_ruteda_190),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.trail_route_error_banner_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    retriedRoute = true
                                    viewModel.retryLoadRoute()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = com.example.ui.theme.PillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("retry_osm_route_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.state_Close_or_retry), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Top action buttons (Back & Fullscreen hint)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 76.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("trail_detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_back),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = com.example.ui.theme.PillShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                        shadowElevation = 4.dp,
                        modifier = Modifier.clickable { onOpenFullscreenMap(trailId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.ui_traildetailscreen_fuldsk_rmskort_194),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_fuldsk_rm_195),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (heroPhoto != null) {
                        TrailHeroToggleChip(showingPhoto = showHeroPhoto, onToggle = { showHeroPhoto = !showHeroPhoto })
                    }
                }

                val segmentsCount = trailGeometry?.segments?.size ?: 0
                if (segmentsCount == 0 && isLoading) {
                    Surface(
                        shape = com.example.ui.theme.CardShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ui_fullscreenmapscreen_henter_rutedata_live_fra_ope_51),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else if (segmentsCount > 0 && !heroVisible) {
                    Surface(
                        shape = com.example.ui.theme.TileShape,
                        color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.78f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 8.dp, end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(DanskStiTheme.colors.success)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val partWord = if (segmentsCount == 1) stringResource(R.string.trail_segment_singular) else stringResource(R.string.trail_segment_plural)
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_live_osm_196, segmentsCount, partWord),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                }
            }
        }

        val detailsSection: @Composable (Modifier) -> Unit = { detailsModifier ->
            TrailDetailDetailsSection(
                trailId = trailId,
                t = t,
                points = points,
                osmRelationTags = effectiveOsmTags,
                totalKm = totalKm,
                elevationGain = elevationGain,
                elevationLoss = elevationLoss,
                estimatedDays = estimatedDays,
                routeType = routeType,
                lengthIsEstimate = trailLength.isEstimate,
                hasRouteData = points.isNotEmpty(),
                isSaved = isSaved,
                downloadedTrail = downloadedTrail,
                surfaceMix = surfaceMix,
                isSyncingPois = isSyncingPois,
                longestGapWithoutWaterKm = longestGapWithoutWaterKm,
                longestGapWithoutOvernightKm = longestGapWithoutOvernightKm,
                overnightSpots = overnightSpots,
                waterAndToilets = waterAndToilets,
                shops = shops,
                transports = transports,
                weatherStart = weatherStart,
                weatherEnd = weatherEnd,
                selectedTabIndex = selectedTabIndex,
                onSelectTab = { selectedTabIndex = it },
                useSideBySide = useSideBySide,
                viewModel = viewModel,
                onPlanTrip = onPlanTrip,
                onOpenFullscreenMap = onOpenFullscreenMap,
                onDownloadOffline = onDownloadOffline,
                modifier = detailsModifier
            )
        }

        if (useSideBySide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("trail_detail_side_by_side_row")
            ) {
                mapSection(Modifier.weight(0.45f).fillMaxHeight())
                detailsSection(Modifier.weight(0.55f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(headerCollapse)
                    .testTag("trail_detail_vertical_column")
            ) {
                val headerPx = if (headerHeightPx.isNaN()) headerMaxPx else headerHeightPx.coerceIn(headerMinPx, headerMaxPx)
                mapSection(Modifier.fillMaxWidth().height(with(headerDensity) { headerPx.toDp() }))
                detailsSection(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}
