package com.example.ui.navigation

import android.content.Context
import android.graphics.DashPathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.FriTeltningEntity
import com.example.data.model.GeoPointDto
import com.example.data.model.PlannedRoute
import com.example.data.model.PoiEntity
import com.example.data.model.RoutePoint
import com.example.data.model.ShelterEntity
import com.example.data.model.TrailSegmentType
import com.example.data.model.TripStage
import com.example.data.model.UserHazardNoteEntity
import com.example.service.NavigationLiveState
import com.example.ui.theme.DanskStiColors
import com.example.ui.theme.DarkDanskStiColors
import com.example.ui.theme.LightDanskStiColors
import com.example.util.GeoUtils
import com.example.util.MapIconUtils
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.util.Locale

/**
 * High-performance, lifecycle-safe overlay manager for OpenStreetMap (osmdroid).
 * Requirement D & B:
 * - Persistent overlays, NEVER clears overlays on GPS tick.
 * - Route line: 10 dp casing underneath, 6 dp plannedRoute on top. Walked: 6 dp walkedRoute.
 * - Small direction chevron every 250 m.
 * - Ferry segments: dashed blue line with ferry marker and text "Færge - tjek sejlplan".
 * - Tonight camp: thin dashed line when detour > 50 m.
 * - Clustered POIs (Shelters, fri teltning, water, toilets, shops, transit).
 * - Fri teltning polygons draw only at zoom 11 and above.
 */
class NavigationMapOverlayManager(
    private val mapView: MapView,
    private val context: Context,
    private var danskStiColors: DanskStiColors = LightDanskStiColors,
    private val onSelectPoi: (Any) -> Unit
) {

    private val density = context.resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private fun Polyline.safeSetPoints(pts: List<GeoPoint>) {
        try {
            setPoints(pts)
        } catch (_: Exception) {}
    }

    private fun Polygon.safeSetPoints(pts: List<GeoPoint>) {
        try {
            points = pts
        } catch (_: Exception) {}
    }

    // Permanent Route Overlays
    private val casingPolyline = Polyline(mapView).apply {
        outlinePaint.color = danskStiColors.routeCasing.toArgb()
        outlinePaint.strokeWidth = dp(10f)
        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
        outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
    }

    private val routePolyline = Polyline(mapView).apply {
        outlinePaint.color = danskStiColors.plannedRoute.toArgb()
        outlinePaint.strokeWidth = dp(6f)
        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
        outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
    }

    private val walkedPolyline = Polyline(mapView).apply {
        outlinePaint.color = danskStiColors.walkedRoute.toArgb()
        outlinePaint.strokeWidth = dp(6f)
        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
        outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
    }

    // Route, Ferry & Detour Overlays
    private val walkOverlays = mutableListOf<org.osmdroid.views.overlay.Overlay>()
    private val ferryOverlays = mutableListOf<org.osmdroid.views.overlay.Overlay>()
    private val chevronMarkers = mutableListOf<Marker>()

    private val campDetourPolyline = Polyline(mapView).apply {
        outlinePaint.color = danskStiColors.overnight.toArgb()
        outlinePaint.strokeWidth = dp(3f)
        outlinePaint.pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(6f)), 0f)
    }

    private val backToRoutePolyline = Polyline(mapView).apply {
        outlinePaint.color = danskStiColors.offRoute.toArgb()
        outlinePaint.strokeWidth = dp(4.5f)
        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
        outlinePaint.pathEffect = DashPathEffect(floatArrayOf(dp(10f), dp(8f)), 0f)
    }

    private val campDetourMarker = Marker(mapView).apply {
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        infoWindow = null
    }

    private val tonightCampMarker = Marker(mapView).apply {
        icon = MapIconUtils.getNightCampIcon(context)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        title = context.getString(R.string.nav_overlay_tonight_title)
        infoWindow = null
    }

    // Dynamic POI & Polygon overlays
    private val friTeltningPolygons = mutableListOf<Polygon>()
    private val hazardMarkers = mutableListOf<Marker>()

    // Unified Clustered POI Layer (Requirement B)
    private val poiClusterOverlay = PoiClusterOverlay(context) { mapPoi ->
        if (mapPoi.payload != null) {
            onSelectPoi(mapPoi.payload)
        }
    }

    // GPS accuracy circle (> 15m)
    private val accuracyPolygon = Polygon(mapView).apply {
        outlinePaint.color = danskStiColors.plannedRoute.copy(alpha = 0.27f).toArgb()
        outlinePaint.strokeWidth = dp(1.5f)
        fillPaint.color = danskStiColors.plannedRoute.copy(alpha = 0.13f).toArgb()
    }

    // User position marker (ic_user_heading)
    private val userMarker = Marker(mapView).apply {
        icon = ContextCompat.getDrawable(context, R.drawable.ic_user_heading)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        title = context.getString(R.string.nav_overlay_your_position)
        infoWindow = null
    }

    private var currentRouteId: Long = -1L
    private var currentRouteIsDark: Boolean? = null
    private var allRouteGeoPoints: List<GeoPoint> = emptyList()
    private var routePointsData: List<RoutePoint> = emptyList()

    init {
        // Add permanent base overlays to mapView in bottom-to-top layer order
        mapView.overlays.add(casingPolyline)
        mapView.overlays.add(routePolyline)
        mapView.overlays.add(walkedPolyline)
        mapView.overlays.add(campDetourPolyline)
        mapView.overlays.add(backToRoutePolyline)
        mapView.overlays.add(campDetourMarker)
        mapView.overlays.add(tonightCampMarker)
        mapView.overlays.add(poiClusterOverlay)
        mapView.overlays.add(accuracyPolygon)
        mapView.overlays.add(userMarker)
    }

    /**
     * Updates the dashed "Rut mig tilbage" line without changing the planned route.
     */
    fun setBackToRoutePoints(points: List<com.example.util.routing.RoutePoint3D>) {
        if (points.size < 2) {
            backToRoutePolyline.safeSetPoints(emptyList())
        } else {
            backToRoutePolyline.safeSetPoints(points.map { GeoPoint(it.lat, it.lng) })
        }
        mapView.invalidate()
    }

    /**
     * Configures the planned route polylines and 250m chevrons once when the route or dark mode changes.
     */
    fun setPlannedRoute(
        route: PlannedRoute,
        isDark: Boolean = false,
        colors: DanskStiColors = if (isDark) DarkDanskStiColors else LightDanskStiColors
    ) {
        if (currentRouteId == route.planId && currentRouteIsDark == isDark && allRouteGeoPoints.isNotEmpty() && danskStiColors == colors) {
            return
        }
        currentRouteId = route.planId
        currentRouteIsDark = isDark
        danskStiColors = colors
        routePointsData = route.points

        casingPolyline.outlinePaint.color = colors.routeCasing.toArgb()
        routePolyline.outlinePaint.color = colors.plannedRoute.toArgb()
        walkedPolyline.outlinePaint.color = colors.walkedRoute.toArgb()
        campDetourPolyline.outlinePaint.color = colors.overnight.toArgb()
        backToRoutePolyline.outlinePaint.color = colors.offRoute.toArgb()
        accuracyPolygon.outlinePaint.color = colors.plannedRoute.copy(alpha = 0.27f).toArgb()
        accuracyPolygon.fillPaint.color = colors.plannedRoute.copy(alpha = 0.13f).toArgb()

        val geoPoints = route.points.map { GeoPoint(it.lat, it.lng) }
        allRouteGeoPoints = geoPoints

        casingPolyline.safeSetPoints(emptyList())
        routePolyline.safeSetPoints(emptyList())
        walkedPolyline.safeSetPoints(emptyList())

        walkOverlays.forEach { mapView.overlays.remove(it) }
        walkOverlays.clear()
        ferryOverlays.forEach { mapView.overlays.remove(it) }
        ferryOverlays.clear()
        chevronMarkers.forEach { mapView.overlays.remove(it) }
        chevronMarkers.clear()

        // Group points into contiguous segments by segmentIndex and segmentType
        val segments = mutableListOf<MutableList<RoutePoint>>()
        var curSegment = mutableListOf<RoutePoint>()
        var curSegIdx = -1
        var curType = TrailSegmentType.WALK

        for (pt in route.points) {
            if (curSegment.isEmpty()) {
                curSegment.add(pt)
                curSegIdx = pt.segmentIndex
                curType = pt.segmentType
                continue
            }
            if (pt.segmentIndex != curSegIdx || pt.segmentType != curType) {
                if (curSegment.size >= 2) {
                    segments.add(curSegment)
                }
                curSegment = mutableListOf(pt)
                curSegIdx = pt.segmentIndex
                curType = pt.segmentType
            } else {
                curSegment.add(pt)
            }
        }
        if (curSegment.size >= 2) {
            segments.add(curSegment)
        }

        val casingColor = colors.routeCasing.toArgb()
        val routeColor = colors.plannedRoute.toArgb()

        // Draw each WALK segment with its own casing and route line (gaps are NEVER drawn as a solid line)
        val insertBaseIdx = mapView.overlays.indexOf(walkedPolyline).coerceAtLeast(0)
        for (seg in segments.filter { it.first().segmentType == TrailSegmentType.WALK }) {
            val casing = Polyline(mapView).apply {
                outlinePaint.color = casingColor
                outlinePaint.strokeWidth = dp(10f)
                outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                setPoints(seg.map { GeoPoint(it.lat, it.lng) })
            }
            val routeLine = Polyline(mapView).apply {
                outlinePaint.color = routeColor
                outlinePaint.strokeWidth = dp(6f)
                outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                setPoints(seg.map { GeoPoint(it.lat, it.lng) })
            }
            walkOverlays.add(casing)
            walkOverlays.add(routeLine)
            mapView.overlays.add(insertBaseIdx, casing)
            mapView.overlays.add(insertBaseIdx + 1, routeLine)
        }

        // 1. Build small direction chevron every 250 m on walk segments
        val chevronIcon = ContextCompat.getDrawable(context, R.drawable.ic_chevron_dir)
        var lastChevronKm = 0.0

        for (seg in segments.filter { it.first().segmentType == TrailSegmentType.WALK }) {
            for (i in 0 until seg.size - 1) {
                val pt = seg[i]
                val nextPt = seg[i + 1]
                if (pt.walkKm - lastChevronKm >= 0.25) { // every 250m
                    lastChevronKm = pt.walkKm
                    val bearing = GeoUtils.bearing(pt.lat, pt.lng, nextPt.lat, nextPt.lng)
                    val chevron = Marker(mapView).apply {
                        position = GeoPoint(pt.lat, pt.lng)
                        icon = chevronIcon
                        rotation = bearing
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        infoWindow = null
                    }
                    chevronMarkers.add(chevron)
                    mapView.overlays.add(chevron)
                }
            }
        }

        // 2. Build Ferry Segments (dashed blue line + text)
        for (fSeg in segments.filter { it.first().segmentType == TrailSegmentType.FERRY }) {
            val ferryLine = Polyline(mapView).apply {
                outlinePaint.color = colors.plannedRoute.toArgb()
                outlinePaint.strokeWidth = dp(4f)
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(dp(12f), dp(8f)), 0f)
                setPoints(fSeg.map { GeoPoint(it.lat, it.lng) })
            }
            ferryOverlays.add(ferryLine)
            mapView.overlays.add(ferryLine)

            val midPt = fSeg[fSeg.size / 2]
            val ferryMarker = Marker(mapView).apply {
                position = GeoPoint(midPt.lat, midPt.lng)
                icon = ContextCompat.getDrawable(context, R.drawable.ic_poi_transit)
                title = context.getString(R.string.nav_overlay_ferry_check_schedule)
                subDescription = context.getString(R.string.nav_overlay_ferry_sub)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                infoWindow = null
            }
            ferryOverlays.add(ferryMarker)
            mapView.overlays.add(ferryMarker)
        }

        // 3. Stage overnight camp markers (Phase 11 Requirement E)
        for (stg in route.stages) {
            if (stg.stopLat != 0.0 && stg.stopLng != 0.0) {
                val stageMarker = Marker(mapView).apply {
                    position = GeoPoint(stg.stopLat, stg.stopLng)
                    icon = MapIconUtils.getNightCampIcon(context)
                    title = "⛺ ${stg.stopName}"
                    subDescription = com.example.util.AppLocaleHelper.str(
                        context,
                        com.example.R.string.nav_marker_stage_goal_sub_fmt,
                        stg.dayNumber,
                        String.format(Locale.getDefault(), "%.1f", stg.stageKm),
                        stg.stopType
                    )
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    infoWindow = null
                    setOnMarkerClickListener { _, _ ->
                        onSelectPoi(stg)
                        true
                    }
                }
                walkOverlays.add(stageMarker)
                mapView.overlays.add(stageMarker)
            }
        }

        mapView.invalidate()
    }

    /**
     * Updates tonight's camp marker and draws thin dashed detour line if detour > 50 m.
     */
    fun updateTonightCamp(stage: TripStage?, allPoints: List<GeoPointDto>) {
        if (stage == null || stage.stopLat == 0.0) {
            tonightCampMarker.isEnabled = false
            campDetourPolyline.safeSetPoints(emptyList())
            campDetourMarker.isEnabled = false
            return
        }

        val campPt = GeoPointDto(stage.stopLat, stage.stopLng)
        val routePts = if (allPoints.isNotEmpty()) allPoints else routePointsData.map { GeoPointDto(it.lat, it.lng) }

        tonightCampMarker.isEnabled = true
        tonightCampMarker.position = GeoPoint(campPt.lat, campPt.lng)
        tonightCampMarker.title = "⛺ ${stage.stopName}"
        tonightCampMarker.subDescription = com.example.util.AppLocaleHelper.str(
            context,
            com.example.R.string.nav_marker_tonight_goal_sub_fmt,
            stage.dayNumber,
            String.format(Locale.getDefault(), "%.1f", stage.stageKm)
        )
        tonightCampMarker.setOnMarkerClickListener { _, _ ->
            onSelectPoi(stage)
            true
        }

        // Check detour from route
        if (routePts.isNotEmpty()) {
            val snapped = GeoUtils.snapPointToPolyline(campPt, routePts)
            val detourM = GeoUtils.distanceMeters(campPt, snapped)

            if (detourM > 50.0) {
                campDetourPolyline.safeSetPoints(listOf(GeoPoint(snapped.lat, snapped.lng), GeoPoint(campPt.lat, campPt.lng)))
                campDetourMarker.isEnabled = true
                campDetourMarker.position = GeoPoint((campPt.lat + snapped.lat) / 2.0, (campPt.lng + snapped.lng) / 2.0)
                campDetourMarker.title = com.example.util.AppLocaleHelper.str(
                    context,
                    com.example.R.string.nav_marker_detour_to_camp_fmt,
                    detourM.toInt()
                )
                campDetourMarker.icon = MapIconUtils.getCrosshairIcon(context)
            } else {
                campDetourPolyline.safeSetPoints(emptyList())
                campDetourMarker.isEnabled = false
            }
        }
    }

    /**
     * Updates POIs using the unified Clustered POI Layer (Requirement B).
     * Fri teltning polygons draw only at zoom 11 and above.
     */
    fun updatePois(
        shelters: List<ShelterEntity>,
        showShelters: Boolean,
        toilets: List<PoiEntity>,
        showToilets: Boolean,
        waters: List<PoiEntity>,
        showWater: Boolean,
        shops: List<PoiEntity> = emptyList(),
        showShops: Boolean = true,
        hazards: List<UserHazardNoteEntity>,
        showHazards: Boolean,
        parsedFriTeltning: List<Pair<FriTeltningEntity, List<GeoPointDto>>>,
        showFriTeltning: Boolean
    ) {
        val zoom = mapView.zoomLevelDouble

        // 1. Fri Teltning Polygons (only at zoom 11 and above)
        friTeltningPolygons.forEach { mapView.overlays.remove(it) }
        friTeltningPolygons.clear()

        if (showFriTeltning && zoom >= 11.0) {
            parsedFriTeltning.forEach { (ft, boundaryPts) ->
                if (boundaryPts.size >= 3) {
                    val polygon = Polygon(mapView).apply {
                        points = boundaryPts.map { GeoPoint(it.lat, it.lng) }
                        fillPaint.color = danskStiColors.success.copy(alpha = com.example.ui.theme.Alpha.Tint).toArgb()
                        outlinePaint.color = danskStiColors.success.copy(alpha = 0.5f).toArgb()
                        outlinePaint.strokeWidth = dp(1.5f)
                        title = ft.name
                        subDescription = ft.forestType?.takeIf { it.isNotBlank() }?.let {
                            com.example.util.AppLocaleHelper.str(context, com.example.R.string.nav_marker_fri_teltning_sub_fmt, it)
                        } ?: com.example.util.AppLocaleHelper.str(context, com.example.R.string.explore_filter_fri_teltning)
                        setOnClickListener { _, _, _ ->
                            onSelectPoi(ft)
                            true
                        }
                    }
                    friTeltningPolygons.add(polygon)
                    mapView.overlays.add(0, polygon) // Add behind routes
                }
            }
        }

        // 2. Build items for Unified Clustered Layer
        val clusterItems = mutableListOf<MapPoiItem>()

        if (showShelters) {
            val bookingReqLabel = com.example.util.AppLocaleHelper.str(context, com.example.R.string.poi_booking_required)
            val freeUseLabel = com.example.util.AppLocaleHelper.str(context, com.example.R.string.nav_marker_free_use)
            shelters.forEach { sh ->
                clusterItems.add(
                    MapPoiItem(
                        id = sh.id,
                        type = "shelter",
                        name = sh.name,
                        subText = com.example.util.AppLocaleHelper.str(
                            context,
                            com.example.R.string.nav_marker_shelter_sub_fmt,
                            sh.ownership.orEmpty(),
                            sh.capacity?.toString().orEmpty(),
                            if (sh.bookingRequired) bookingReqLabel else freeUseLabel
                        ),
                        lat = sh.lat,
                        lng = sh.lng,
                        payload = sh
                    )
                )
            }
        }

        if (showFriTeltning) {
            parsedFriTeltning.forEach { (ft, _) ->
                clusterItems.add(
                    MapPoiItem(
                        id = ft.id,
                        type = "tent",
                        name = ft.name,
                        subText = com.example.util.AppLocaleHelper.str(
                            context,
                            com.example.R.string.nav_marker_fri_teltning_allowed_fmt,
                            ft.zoneType
                        ),
                        lat = ft.centerLat,
                        lng = ft.centerLng,
                        payload = ft
                    )
                )
            }
        }

        if (showToilets) {
            toilets.forEach { t ->
                clusterItems.add(
                    MapPoiItem(
                        id = t.id,
                        type = "toilet",
                        name = t.name,
                        subText = com.example.util.AppLocaleHelper.str(
                            context,
                            com.example.R.string.nav_marker_public_toilet_fmt,
                            t.access.orEmpty()
                        ),
                        lat = t.lat,
                        lng = t.lng,
                        payload = t
                    )
                )
            }
        }

        if (showWater) {
            val drinkingWaterSub = com.example.util.AppLocaleHelper.str(context, com.example.R.string.nav_marker_drinking_water)
            waters.forEach { w ->
                clusterItems.add(
                    MapPoiItem(
                        id = w.id,
                        type = "water",
                        name = w.name,
                        subText = drinkingWaterSub,
                        lat = w.lat,
                        lng = w.lng,
                        payload = w
                    )
                )
            }
        }

        if (showShops) {
            val shoppingSub = com.example.util.AppLocaleHelper.str(context, com.example.R.string.nav_marker_shopping)
            shops.forEach { s ->
                clusterItems.add(
                    MapPoiItem(
                        id = s.id,
                        type = "shop",
                        name = s.name,
                        subText = shoppingSub,
                        lat = s.lat,
                        lng = s.lng,
                        payload = s
                    )
                )
            }
        }

        poiClusterOverlay.setItems(clusterItems)

        // 3. Hazards (kept as individual markers for immediate safety visibility)
        hazardMarkers.forEach { mapView.overlays.remove(it) }
        hazardMarkers.clear()
        if (showHazards) {
            hazards.forEach { h ->
                val m = Marker(mapView).apply {
                    position = GeoPoint(h.lat, h.lng)
                    icon = MapIconUtils.getHazardIcon(context)
                    title = h.title
                    subDescription = h.description
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    infoWindow = null
                    setOnMarkerClickListener { _, _ ->
                        onSelectPoi(h)
                        true
                    }
                }
                hazardMarkers.add(m)
                mapView.overlays.add(m)
            }
        }

        mapView.invalidate()
    }

    /**
     * FAST Location Tick: updates user marker, heading, walked polyline, and accuracy circle.
     * NEVER calls overlays.clear()!
     */
    fun onLocationTick(state: NavigationLiveState, followUser: Boolean) {
        val lat = state.currentLat
        val lng = state.currentLng

        if (lat == null || lng == null) {
            userMarker.isEnabled = false
            accuracyPolygon.safeSetPoints(emptyList())
            return
        }

        userMarker.isEnabled = true
        userMarker.position = GeoPoint(lat, lng)
        userMarker.rotation = state.bearing

        // Accuracy circle when accuracy > 15m
        if (state.accuracyM > 15f) {
            accuracyPolygon.safeSetPoints(Polygon.pointsAsCircle(userMarker.position, state.accuracyM.toDouble()))
        } else {
            accuracyPolygon.safeSetPoints(emptyList())
        }

        // Update walked polyline (6 dp grey) up to current position
        if (routePointsData.isNotEmpty() && state.totalDistanceWalkedKm > 0.0) {
            val walkedPts = mutableListOf<GeoPoint>()
            for (pt in routePointsData) {
                if (pt.walkKm <= state.totalDistanceWalkedKm) {
                    walkedPts.add(GeoPoint(pt.lat, pt.lng))
                } else {
                    break
                }
            }
            if (state.currentSnappedPoint != null) {
                walkedPts.add(GeoPoint(state.currentSnappedPoint.lat, state.currentSnappedPoint.lng))
            }
            walkedPolyline.safeSetPoints(walkedPts)
        }

        if (followUser) {
            mapView.controller.animateTo(userMarker.position)
        }

        mapView.invalidate()
    }
}
