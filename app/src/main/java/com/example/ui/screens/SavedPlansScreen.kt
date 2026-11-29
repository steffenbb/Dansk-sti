package com.example.ui.screens

import com.example.ui.theme.stiHeading
import com.example.ui.theme.staggeredAppear
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.DanskStiApp
import com.example.R
import com.example.data.model.TripPlanEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.CardShape
import com.example.ui.theme.Spacing
import com.example.ui.viewmodel.SavedViewModel
import com.example.util.routing.BRouterSegments
import kotlinx.coroutines.launch

/** Mine ture's groups (UX batch 3). OFFLINE is opened from the offline summary row, not a chip. */
enum class LibrarySegment(val titleRes: Int, val tag: String) {
    TURE(R.string.library_tab_trips, "library_tab_ture"),
    STEDER(R.string.library_tab_places, "library_tab_steder"),
    HISTORIK(R.string.library_tab_history, "library_tab_historik"),
    OFFLINE(R.string.library_tab_offline, "library_tab_offline")
}

/**
 * Mine ture (library):
 * - A "Fortsæt" card for a started trip, an offline summary row, then the groups Ture (plans and
 *   routes), Steder (points) and Historik (recordings); empty groups are hidden.
 * - Each item opens in the planner or on the map.
 * - Swipe to delete with "Fortryd" snackbar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedPlansScreen(
    onTrailClick: (String) -> Unit,
    onStartNavigation: (Long) -> Unit,
    onCreateNewCustomRoute: () -> Unit = {},
    onEditCustomRoute: (Long) -> Unit = {},
    onEditPlan: (TripPlanEntity) -> Unit = {},
    onOpenPointOnMap: (lat: Double, lng: Double, label: String) -> Unit = { _, _, _ -> },
    onExploreTrails: () -> Unit = {},
    onOpenMap: () -> Unit = {},
    initialSegmentIndex: Int = 0,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val savedPlans by viewModel.savedPlans.collectAsState()
    val completedPlanIds by viewModel.completedPlanIds.collectAsState()
    val savedTrails by viewModel.savedTrails.collectAsState()
    val customRoutes by viewModel.customRoutes.collectAsState()
    val customWaypoints by viewModel.customWaypoints.collectAsState()
    val recordedDays by viewModel.recordedDays.collectAsState()
    val downloadedTrails by viewModel.downloadedTrails.collectAsState()
    val gearItemsByPlanId by viewModel.gearItemsByPlanId.collectAsState()
    val diaryEntriesByKey by viewModel.diaryEntriesByKey.collectAsState()
    val routeGeometryHashes by viewModel.routeGeometryHashes.collectAsState()
    val brouterState by viewModel.brouterState.collectAsState()
    val isDownloading by viewModel.isDownloading.collectAsState()
    val downloadProgressText by viewModel.downloadProgressText.collectAsState()
    val resumableTrip by viewModel.resumableTrip.collectAsState()
    val liveNavState by com.example.service.NavigationTrackingService.liveState.collectAsState()

    var activePackingListPlan by remember { mutableStateOf<TripPlanEntity?>(null) }
    var activeDiaryTarget by remember { mutableStateOf<com.example.data.model.RecordedDayStatEntity?>(null) }
    var pendingOfflineDownloadRoute by remember { mutableStateOf<com.example.data.model.CustomRouteEntity?>(null) }
    var pendingOfflineDownloadPlan by remember { mutableStateOf<TripPlanEntity?>(null) }
    var pendingCascadeDeleteRoute by remember { mutableStateOf<com.example.data.model.CustomRouteEntity?>(null) }
    var pendingCascadeDeletePlan by remember { mutableStateOf<TripPlanEntity?>(null) }

    var selectedSegmentIndex by rememberSaveable { mutableIntStateOf(initialSegmentIndex.coerceIn(0, LibrarySegment.values().lastIndex)) }
    val segments = LibrarySegment.values()
    var isSegmentsExpanded by remember { mutableStateOf(false) }

    val deletedMsg = stringResource(R.string.library_deleted_snackbar)
    val undoLabel = stringResource(R.string.library_undo_action)

    var activeSnackbarJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    androidx.compose.runtime.DisposableEffect(lifecycleOwner, viewModel) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                activeSnackbarJob?.cancel()
                snackbarHostState.currentSnackbarData?.dismiss()
                viewModel.commitPendingDelete()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            activeSnackbarJob?.cancel()
            viewModel.commitPendingDelete()
        }
    }

    // Polish P3: every delete here is felt as well as seen (the snackbar offers Fortryd)
    val deleteHaptics = com.example.ui.components.rememberHaptics()
    fun showUndoSnackbar(itemName: String) {
        deleteHaptics(com.example.ui.components.HapticKind.REJECT, "deleted_with_undo")
        activeSnackbarJob?.cancel()
        activeSnackbarJob = coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "$deletedMsg: $itemName",
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastDelete()
            } else if (result == SnackbarResult.Dismissed) {
                viewModel.commitPendingDelete()
            }
        }
    }

    val segmentCounts = mapOf(
        LibrarySegment.TURE to savedPlans.size + customRoutes.size + savedTrails.size,
        LibrarySegment.STEDER to customWaypoints.size,
        LibrarySegment.HISTORIK to recordedDays.size
    )
    val libraryIsEmpty = segmentCounts.values.all { it == 0 }
    // A group that empties (e.g. last item deleted) falls back to the first group with content
    val selectedSegment = segments[selectedSegmentIndex].let { sel ->
        if (sel != LibrarySegment.OFFLINE && (segmentCounts[sel] ?: 0) == 0) {
            segmentCounts.entries.firstOrNull { it.value > 0 }?.key ?: sel
        } else sel
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.testTag("library_snackbar_host")
            )
        },
        floatingActionButton = {
            // Only once there is something in the library; the empty state has its own actions
            if (!libraryIsEmpty) FloatingActionButton(
                onClick = onCreateNewCustomRoute,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_new_custom_route")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.ui_savedplansscreen_opret_ny_rute_171))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.map_tool_plan_route),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // Header
            val isDeviceOnline = com.example.ui.components.rememberIsOnline()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.stiHeading().weight(1f)
                )
            }
            com.example.ui.components.OfflineBanner(visible = !isDeviceOnline)

            // Groups with content, as chips with counts
            if (!libraryIsEmpty) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.s4, vertical = Spacing.s2),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    segments.filter { it != LibrarySegment.OFFLINE && (segmentCounts[it] ?: 0) > 0 }.forEach { seg ->
                        LibrarySegmentChip(
                            seg = seg,
                            count = segmentCounts[seg] ?: 0,
                            isSelected = selectedSegment == seg,
                            onClick = { selectedSegmentIndex = seg.ordinal }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.s1))

            // The "Fortsæt" card and the offline row scroll with each list, so small screens keep
            // the full height for the list itself
            val resumeTripToShow = resumableTrip?.takeIf { trip ->
                // The bottom bar already shows a trip that is being tracked
                !(liveNavState.isTracking && liveNavState.planId == trip.plan.id)
            }
            val libraryHeaderItems: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
                resumeTripToShow?.let { trip ->
                    item(key = "resume_trip") {
                        ResumeTripCard(trip = trip, onContinue = { onStartNavigation(trip.plan.id) })
                    }
                }
                item(key = "offline_summary") {
                    OfflineSummaryRow(
                        count = downloadedTrails.size,
                        totalBytes = downloadedTrails.sumOf { it.sizeBytes },
                        selected = selectedSegment == LibrarySegment.OFFLINE,
                        onClick = {
                            selectedSegmentIndex = if (selectedSegment == LibrarySegment.OFFLINE) LibrarySegment.TURE.ordinal else LibrarySegment.OFFLINE.ordinal
                        }
                    )
                }
            }

            // Segment Content
            when {
                selectedSegment != LibrarySegment.OFFLINE && libraryIsEmpty -> {
                    // One clear start for a new user (UX batch 3)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = Spacing.s4),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s3)
                    ) {
                        libraryHeaderItems()
                        item(key = "library_empty") {
                    EmptyStateView(
                        icon = Icons.Rounded.Route,
                        sentence = stringResource(R.string.library_empty_all),
                        actionLabel = stringResource(R.string.library_empty_plans_action),
                        onAction = onCreateNewCustomRoute,
                        actionTestTag = "empty_plans_action_button",
                        secondaryActionLabel = stringResource(R.string.library_empty_explore_action),
                        onSecondaryAction = onExploreTrails,
                        secondaryActionTestTag = "empty_library_explore_button",
                        illustrated = true
                    )
                        }
                    }
                }

                selectedSegment == LibrarySegment.TURE -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_plans_list"),
                        contentPadding = PaddingValues(
                            start = Spacing.s4,
                            end = Spacing.s4,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s3)
                    ) {
                        libraryHeaderItems()
                        if (savedPlans.isNotEmpty()) {
                        item(key = "header_plans") { LibrarySectionHeader(stringResource(R.string.library_tab_plans)) }
                            items(savedPlans, key = { "plan_${it.id}" }) { plan ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(savedPlans.indexOf(plan))) {
                                val hasOfflinePlan = downloadedTrails.any { it.trailId == "plan:${plan.id}" }
                                SwipeToDeleteWrapper(
                                    itemKey = "plan_${plan.id}",
                                    onDismissed = {
                                        if (hasOfflinePlan) {
                                            pendingCascadeDeletePlan = plan
                                        } else {
                                            viewModel.deletePlanWithUndo(plan)
                                            showUndoSnackbar(plan.trailName)
                                        }
                                    }
                                ) {
                                    TripPlanLibraryCard(
                                        plan = plan,
                                        isCompleted = plan.id in completedPlanIds,
                                        gearItems = gearItemsByPlanId[plan.id].orEmpty(),
                                        isDownloadedOffline = hasOfflinePlan,
                                        onOpenInPlanner = { onEditPlan(plan) },
                                        onStartNavigation = { onStartNavigation(plan.id) },
                                        onOpenPackingList = {
                                            viewModel.ensureDefaultGearItemsForPlan(plan)
                                            activePackingListPlan = plan
                                        },
                                        onDownloadOffline = { pendingOfflineDownloadPlan = plan },
                                        onExportGpx = { viewModel.exportTripPlanGpx(context, plan) },
                                        onShare = { viewModel.shareTripPlan(context, plan) },
                                        onDelete = {
                                            if (hasOfflinePlan) {
                                                pendingCascadeDeletePlan = plan
                                            } else {
                                                viewModel.deletePlanWithUndo(plan)
                                                showUndoSnackbar(plan.trailName)
                                            }
                                        }
                                    )
                                }
                                }
                            }
                        }
                        if (customRoutes.isNotEmpty() || savedTrails.isNotEmpty()) {
                        item(key = "header_routes") { LibrarySectionHeader(stringResource(R.string.library_tab_routes)) }
                        }
                            items(customRoutes, key = { "custom_${it.id}" }) { route ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(customRoutes.indexOf(route))) {
                                val offlineItem = downloadedTrails.find { it.trailId == "route:${route.id}" }
                                val currentHash = routeGeometryHashes[route.id]
                                val isOfflineOutdated = offlineItem?.geometryHash != null &&
                                    currentHash != null &&
                                    offlineItem.geometryHash != currentHash
                                SwipeToDeleteWrapper(
                                    itemKey = "custom_${route.id}",
                                    onDismissed = {
                                        if (offlineItem != null) {
                                            pendingCascadeDeleteRoute = route
                                        } else {
                                            viewModel.deleteCustomRouteWithUndo(route)
                                            showUndoSnackbar(route.name)
                                        }
                                    }
                                ) {
                                    CustomRouteLibraryCard(
                                        route = route,
                                        isDownloadedOffline = offlineItem != null,
                                        isOfflineOutdated = isOfflineOutdated,
                                        onEdit = { onEditCustomRoute(route.id) },
                                        onDownloadOffline = { pendingOfflineDownloadRoute = route },
                                        onDelete = {
                                            if (offlineItem != null) {
                                                pendingCascadeDeleteRoute = route
                                            } else {
                                                viewModel.deleteCustomRouteWithUndo(route)
                                                showUndoSnackbar(route.name)
                                            }
                                        }
                                    )
                                }
                                }
                            }

                            items(savedTrails, key = { "saved_trail_${it.id}" }) { trail ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(savedTrails.indexOf(trail))) {
                                SwipeToDeleteWrapper(
                                    itemKey = "saved_trail_${trail.id}",
                                    onDismissed = {
                                        viewModel.unsaveTrailWithUndo(trail.id)
                                        showUndoSnackbar(trail.name)
                                    }
                                ) {
                                    SavedTrailLibraryCard(
                                        trail = trail,
                                        onClick = { onTrailClick(trail.id) },
                                        onRemove = {
                                            viewModel.unsaveTrailWithUndo(trail.id)
                                            showUndoSnackbar(trail.name)
                                        }
                                    )
                                }
                                }
                            }
                    }
                }

                selectedSegment == LibrarySegment.STEDER -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_points_list"),
                        contentPadding = PaddingValues(
                            start = Spacing.s4,
                            end = Spacing.s4,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s3)
                    ) {
                        libraryHeaderItems()
                            items(customWaypoints, key = { "wp_${it.id}" }) { wp ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(customWaypoints.indexOf(wp))) {
                                SwipeToDeleteWrapper(
                                    itemKey = "wp_${wp.id}",
                                    onDismissed = {
                                        viewModel.deleteWaypointWithUndo(wp)
                                        showUndoSnackbar(wp.name)
                                    }
                                ) {
                                    WaypointLibraryCard(
                                        waypoint = wp,
                                        onClick = { onOpenPointOnMap(wp.lat, wp.lng, wp.name) },
                                        onDelete = {
                                            viewModel.deleteWaypointWithUndo(wp)
                                            showUndoSnackbar(wp.name)
                                        },
                                        onDeletePhoto = {
                                            viewModel.deleteWaypointPhotoWithUndo(wp)
                                            showUndoSnackbar(context.getString(R.string.undo_item_photo_fmt, wp.name))
                                        }
                                    )
                                }
                                }
                            }
                    }
                }

                selectedSegment == LibrarySegment.HISTORIK -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_recordings_list"),
                        contentPadding = PaddingValues(
                            start = Spacing.s4,
                            end = Spacing.s4,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s3)
                    ) {
                        libraryHeaderItems()
                            items(recordedDays, key = { "rec_${it.planId}_${it.dayNumber}" }) { rec ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(recordedDays.indexOf(rec))) {
                                SwipeToDeleteWrapper(
                                    itemKey = "rec_${rec.planId}_${rec.dayNumber}",
                                    onDismissed = {
                                        viewModel.deleteRecordingWithUndo(rec)
                                        showUndoSnackbar(context.getString(R.string.undo_item_day_fmt, rec.dayNumber))
                                    }
                                ) {
                                    RecordingLibraryCard(
                                        recording = rec,
                                        diaryEntry = diaryEntriesByKey["${rec.planId}_${rec.dayNumber}"],
                                        onClick = { onStartNavigation(rec.planId) },
                                        onOpenDiary = { activeDiaryTarget = rec },
                                        onDelete = {
                                            viewModel.deleteRecordingWithUndo(rec)
                                            showUndoSnackbar(context.getString(R.string.undo_item_day_fmt, rec.dayNumber))
                                        }
                                    )
                                }
                                }
                            }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("library_offline_list"),
                        contentPadding = PaddingValues(
                            start = Spacing.s4,
                            end = Spacing.s4,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s3)
                    ) {
                        libraryHeaderItems()
                        if (isDownloading) {
                            item(key = "trail_downloading_banner") {
                                Card(
                                    shape = CardShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(Spacing.s4),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(Spacing.s3))
                                        Text(
                                            text = downloadProgressText.ifBlank { stringResource(R.string.offline_downloading_generic) },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        // BRouter Denmark offline routing data card
                        item(key = "brouter_denmark_card") {
                            BRouterOfflineDataCard(
                                brouterState = brouterState,
                                isSegmentsExpanded = isSegmentsExpanded,
                                onToggleSegmentsExpanded = { isSegmentsExpanded = !isSegmentsExpanded },
                                viewModel = viewModel
                            )
                        }

                        if (downloadedTrails.isEmpty()) {
                            item(key = "offline_empty_state") {
                                EmptyStateView(
                                    icon = Icons.Rounded.CloudDone,
                                    sentence = stringResource(R.string.library_empty_offline),
                                    actionLabel = stringResource(R.string.library_empty_offline_action),
                                    onAction = onExploreTrails,
                                    actionTestTag = "empty_offline_action_button"
                                )
                            }
                        } else {
                            items(downloadedTrails, key = { "offline_${it.trailId}" }) { item ->
                                androidx.compose.foundation.layout.Box(Modifier.animateItem().staggeredAppear(downloadedTrails.indexOf(item))) {
                                val customRouteId = item.trailId.removePrefix("route:").toLongOrNull()
                                val currentHash = if (customRouteId != null) routeGeometryHashes[customRouteId] else null
                                val isOutdated = item.geometryHash != null &&
                                    currentHash != null &&
                                    item.geometryHash != currentHash
                                SwipeToDeleteWrapper(
                                    itemKey = "offline_${item.trailId}",
                                    onDismissed = {
                                        viewModel.deleteDownloadedTrailWithUndo(item)
                                        showUndoSnackbar(item.trailName)
                                    }
                                ) {
                                    OfflineTrailLibraryCard(
                                        item = item,
                                        isOutdated = isOutdated,
                                        onClick = { onTrailClick(item.trailId) },
                                        onDelete = {
                                            viewModel.deleteDownloadedTrailWithUndo(item)
                                            showUndoSnackbar(item.trailName)
                                        }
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

    SavedPlansModalsAndDialogs(
        activePackingListPlan = activePackingListPlan,
        onDismissPackingList = { activePackingListPlan = null },
        savedPlans = savedPlans,
        gearItemsByPlanId = gearItemsByPlanId,
        activeDiaryTarget = activeDiaryTarget,
        onDismissDiary = { activeDiaryTarget = null },
        diaryEntriesByKey = diaryEntriesByKey,
        pendingOfflineDownloadRoute = pendingOfflineDownloadRoute,
        pendingOfflineDownloadPlan = pendingOfflineDownloadPlan,
        onClearPendingOfflineDownload = {
            pendingOfflineDownloadRoute = null
            pendingOfflineDownloadPlan = null
        },
        onSwitchToOfflineSegment = { selectedSegmentIndex = LibrarySegment.OFFLINE.ordinal },
        pendingCascadeDeleteRoute = pendingCascadeDeleteRoute,
        pendingCascadeDeletePlan = pendingCascadeDeletePlan,
        onClearPendingCascadeDelete = {
            pendingCascadeDeleteRoute = null
            pendingCascadeDeletePlan = null
        },
        showUndoSnackbar = { showUndoSnackbar(it) },
        viewModel = viewModel
    )
}
