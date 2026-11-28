package com.example.ui.screens

import androidx.compose.ui.graphics.graphicsLayer
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DownloadedTrailEntity
import com.example.data.model.GeoPointDto
import com.example.data.model.TrailEntity
import com.example.data.remote.TrailWeatherInfo
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.OvernightSpotItem
import com.example.ui.viewmodel.PoiSpotItem
import com.example.ui.viewmodel.TrailViewModel
import com.example.util.GeoUtils
import java.util.Locale

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
internal fun TrailDetailDetailsSection(
    trailId: String,
    t: TrailEntity,
    points: List<GeoPointDto>,
    osmRelationTags: Map<String, String>,
    totalKm: Double,
    elevationGain: Int,
    elevationLoss: Int,
    estimatedDays: Int,
    lengthIsEstimate: Boolean = false,
    hasRouteData: Boolean = true,
    routeType: String,
    isSaved: Boolean,
    downloadedTrail: DownloadedTrailEntity?,
    surfaceMix: Map<String, Int>,
    isSyncingPois: Boolean,
    longestGapWithoutWaterKm: Double,
    longestGapWithoutOvernightKm: Double,
    overnightSpots: List<OvernightSpotItem>,
    waterAndToilets: List<PoiSpotItem>,
    shops: List<PoiSpotItem>,
    transports: List<PoiSpotItem>,
    weatherStart: TrailWeatherInfo?,
    weatherEnd: TrailWeatherInfo?,
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    useSideBySide: Boolean,
    viewModel: TrailViewModel,
    onPlanTrip: (String) -> Unit,
    onOpenFullscreenMap: (String) -> Unit,
    onDownloadOffline: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tabFade = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    val firstTab = androidx.compose.runtime.remember { intArrayOf(selectedTabIndex) }
    androidx.compose.runtime.LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex != firstTab[0]) {
            tabFade.snapTo(0f)
            tabFade.animateTo(1f, androidx.compose.animation.core.tween(com.example.ui.theme.Motion.TAB_MS * 2, easing = com.example.ui.theme.Motion.EmphasizedDecelerate))
        }
    }
    val showOfflineConfirmDialog by viewModel.showOfflineConfirmDialog.collectAsState()
    val offlineEstimate by viewModel.offlineEstimate.collectAsState()
    val offlineDownloadError by viewModel.offlineDownloadError.collectAsState()
    val isOfflineMapDownloading by viewModel.isOfflineMapDownloading.collectAsState()
    val offlineMapProgressPct by viewModel.offlineMapProgressPct.collectAsState()
    val startNowStatusMessage by viewModel.startNowStatusMessage.collectAsState()
    val nearestStartTransport by viewModel.nearestStartTransport.collectAsState()
    val nearestEndTransport by viewModel.nearestEndTransport.collectAsState()
    val trailPhotos by viewModel.trailPhotos.collectAsState()
    val curatedTrailInfo by viewModel.curatedTrailInfo.collectAsState()
    val pathFeatureSummary by viewModel.pathFeatureSummary.collectAsState()
    val pathFeatureWarnings by viewModel.pathFeatureWarnings.collectAsState()
    val trailGeometry by viewModel.trailGeometry.collectAsState()
    val highlights by viewModel.highlights.collectAsState()
    val foodPlaces by viewModel.foodPlaces.collectAsState()
    val likelyWater by viewModel.likelyWater.collectAsState()
    val likelyWaterInLongestGap by viewModel.likelyWaterInLongestGap.collectAsState()
    val accommodations by viewModel.accommodations.collectAsState()
    val safetyAccessItems by viewModel.safetyAccessItems.collectAsState()
    val tideInfo by viewModel.tideInfo.collectAsState()
    val restrictedAreaDataMissing by viewModel.restrictedAreaDataMissing.collectAsState()
    var showAllTransportStops by androidx.compose.runtime.remember(trailId) {
        androidx.compose.runtime.mutableStateOf(false)
    }

    if (showOfflineConfirmDialog && offlineEstimate != null) {
        TrailOfflineDownloadDialog(
            trailName = t.name,
            estimate = offlineEstimate!!,
            onConfirm = { viewModel.confirmAndStartOfflineDownload() },
            onDismiss = { viewModel.dismissOfflineConfirmDialog() }
        )
    }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .then(if (useSideBySide) Modifier.statusBarsPadding() else Modifier)
            .testTag("trail_detail_details_column")
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("trail_detail_list"),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Title Block: title, region, data date + "Hentet <dato>" when downloaded
            item {
                val appLocale = com.example.ui.components.rememberAppLocale()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = t.name,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("trail_detail_name")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val computedReg = GeoUtils.computeDanishRegionForTrail(t)
                        val regionLabel = computedReg.ifEmpty { stringResource(R.string.explore_region_after_download) }
                        Text(
                            text = regionLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trail_detail_region")
                        )
                        val formattedOsmDate = GeoUtils.formatOsmTimestampMonthYear(t.osmTimestamp, appLocale)
                        if (formattedOsmDate != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.trail_detail_data_date_fmt, formattedOsmDate),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.testTag("trail_detail_data_date")
                            )
                        }
                    }
                    downloadedTrail?.let { dl ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = com.example.ui.components.formatDownloadedDateDanish(dl.downloadedAt, appLocale, stringResource(R.string.downloaded_date_prefix)),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("trail_detail_downloaded_date")
                        )
                    }
                }
            }

            // Stats Row: Længde, Stigning, Estimeret tid, Type
            item {
                val appLocale = com.example.ui.components.rememberAppLocale()
                val hasRealElevation = elevationGain > 0 || points.any { it.ele != null && it.ele != 0.0 }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            // UX batch 1: no "0,0 km" before download; the catalogue estimate is marked "ca."
                            val kmText = String.format(appLocale, if (lengthIsEstimate) "%.0f" else "%.1f", com.example.ui.theme.countUp(totalKm))
                            StatCardItem(
                                label = stringResource(R.string.trail_detail_stat_length),
                                value = when {
                                    totalKm <= 0.0 -> stringResource(R.string.value_unknown_dash)
                                    lengthIsEstimate -> stringResource(R.string.length_estimate_prefix_fmt, kmText) + " km"
                                    else -> "$kmText km"
                                }
                            )
                        }
                        if (hasRealElevation) {
                            Box(modifier = Modifier.weight(1f)) {
                                StatCardItem(label = stringResource(R.string.trail_detail_stat_ascent), value = "+${com.example.ui.theme.countUp(elevationGain)} m")
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            val daysText = "$estimatedDays ${if (estimatedDays == 1) stringResource(R.string.day_singular) else stringResource(R.string.day_plural)}"
                            StatCardItem(
                                label = stringResource(R.string.trail_detail_stat_estimated_time),
                                value = when {
                                    totalKm <= 0.0 -> stringResource(R.string.value_unknown_dash)
                                    lengthIsEstimate -> stringResource(R.string.length_estimate_prefix_fmt, daysText)
                                    else -> daysText
                                }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            StatCardItem(label = stringResource(R.string.trail_detail_stat_type), value = routeType)
                        }
                    }
                    if (!hasRealElevation) {
                        Text(
                            text = stringResource(R.string.trail_detail_ascent_after_download),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trail_detail_ascent_after_download")
                        )
                    }
                }
            }

            // Action Row of 4 Round Buttons: Gem, Hent offline, Del, Vis på kort
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RoundActionButton(
                        icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        label = if (isSaved) stringResource(R.string.trail_detail_action_saved) else stringResource(R.string.btn_save),
                        tint = if (isSaved) DanskStiTheme.colors.warning else MaterialTheme.colorScheme.primary,
                        onClick = { viewModel.toggleSave() },
                        testTag = "action_save_trail"
                    )

                    val offlineButtonLabel = when {
                        isOfflineMapDownloading -> stringResource(R.string.trail_detail_offline_downloading_fmt, offlineMapProgressPct)
                        downloadedTrail != null -> stringResource(R.string.trail_detail_offline_downloaded)
                        else -> stringResource(R.string.trail_detail_action_download_offline)
                    }
                    RoundActionButton(
                        icon = Icons.Default.CloudDownload,
                        label = offlineButtonLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { viewModel.requestOfflineDownloadEstimate() },
                        testTag = "action_download_offline",
                        progressFraction = if (isOfflineMapDownloading) offlineMapProgressPct / 100f else null
                    )

                    RoundActionButton(
                        icon = Icons.Default.Share,
                        label = stringResource(R.string.trail_detail_action_share),
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = {
                            if (points.isNotEmpty()) {
                                val gpxContent = com.example.util.GpxExporter.generateMultiSegmentGpx(
                                    trail = t,
                                    plan = null,
                                    stages = emptyList(),
                                    trailPoints = points,
                                    shelters = emptyList()
                                )
                                com.example.util.GpxExporter.exportAndShareGpxFile(
                                    context = context,
                                    fileName = com.example.util.GpxExporter.buildSafeGpxFileName(t.name),
                                    gpxContent = gpxContent,
                                    shareTitle = context.getString(R.string.trail_detail_export_gpx_title_fmt, t.name)
                                )
                            } else {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, context.getString(R.string.trail_detail_share_text_fmt, t.name, totalKm))
                                    type = "text/plain"
                                }
                                try {
                                    context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.trail_detail_share_chooser_title)))
                                } catch (_: ActivityNotFoundException) {
                                    com.example.ui.components.AppMessages.show(context.getString(R.string.trail_detail_share_no_app))
                                }
                            }
                        },
                        testTag = "action_share_trail"
                    )

                    RoundActionButton(
                        icon = Icons.Default.Map,
                        label = stringResource(R.string.trail_detail_action_show_on_map),
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenFullscreenMap(trailId) },
                        testTag = "action_show_on_map"
                    )
                }

                // Only open the Offline screen from a "Se offline-kort" link
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.trail_detail_see_offline_maps),
                        style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { onDownloadOffline(trailId) }
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                            .testTag("see_offline_maps_link")
                    )
                }

                offlineDownloadError?.let { errMsg ->
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("trail_offline_error_text")
                    )
                }

                com.example.ui.components.FirstTimeTip(
                    tipId = com.example.ui.components.TipIds.TRAIL_PAGE_OFFLINE,
                    text = stringResource(R.string.tip_trail_page_offline),
                    visibleWhen = downloadedTrail == null && !isOfflineMapDownloading,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Tabs: Oversigt, Overnatning, Vand & mad, Vejr, Transport
            item {
                val tabs = listOf(
                    stringResource(R.string.trail_detail_tab_overview),
                    stringResource(R.string.trail_detail_tab_overnight),
                    stringResource(R.string.trail_detail_tab_water_food),
                    stringResource(R.string.trail_detail_tab_weather),
                    stringResource(R.string.trail_detail_tab_transport)
                )
                val tabTags = listOf(
                    "tab_oversigt",
                    "tab_overnatning",
                    "tab_vand_&_mad",
                    "tab_vejr",
                    "tab_transport"
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { onSelectTab(index) },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTabIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.testTag(tabTags.getOrElse(index) { "tab_$index" })
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // UI audit batch 3: tab contents fade through instead of swapping instantly
            when (selectedTabIndex) {
                0 -> {
                    item {
                        androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                        val appLocale = com.example.ui.components.rememberAppLocale()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (t.description.isNotBlank()) {
                                Text(
                                    text = t.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            curatedTrailInfo?.let { info ->
                                CuratedTrailDescriptionCard(info = info)
                            }

                            // Show relation's description, note, operator, website, from, to and distance tags when present, labelled "Ifølge OpenStreetMap"
                            OsmRelationTagsCard(osmTags = osmRelationTags, trail = t)

                            if (trailPhotos.isNotEmpty()) {
                                TrailCommonsPhotosSection(
                                    photos = trailPhotos,
                                    photoRepository = viewModel.trailPhotoRepository
                                )
                            }

                            if (points.any { it.ele != null && it.ele != 0.0 }) {
                                Text(
                                    text = stringResource(R.string.ui_traildetailscreen_h_jdeprofil_199),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                ElevationProfileCanvas(
                                    points = points,
                                    gainM = elevationGain,
                                    lossM = elevationLoss,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_underlag_200),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SurfaceMixBar(surfaceMix = surfaceMix)

                            TrailSafetyAccessCard(items = safetyAccessItems, areaDataMissing = restrictedAreaDataMissing)

                            PathFeaturesAlongTrailCard(
                                summary = pathFeatureSummary,
                                warnings = pathFeatureWarnings,
                                pathTagsVersion = trailGeometry?.pathTagsVersion ?: 0
                            )

                            TrailHighlightsAlongCard(highlights = highlights, isSyncingPois = isSyncingPois)

                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_forsyning_p_ruten_201),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!hasRouteData && !isSyncingPois) {
                                // UX batch 1: before the route is downloaded the gaps are unknown, not 0,0 km
                                Text(
                                    text = stringResource(R.string.trail_detail_supply_after_download),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("supply_gaps_after_download_text")
                                )
                            } else if (isSyncingPois) {
                                Text(
                                    text = stringResource(R.string.ui_traildetailscreen_henter_data_202),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("supply_gaps_loading_text")
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.ui_traildetailscreen_l_ngste_str_k_uden_vand__203, String.format(appLocale, "%.1f", longestGapWithoutWaterKm), String.format(appLocale, "%.1f", longestGapWithoutOvernightKm)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("supply_gaps_summary_text")
                                )
                            }
                        }
                        }
                    }
                }

                1 -> {
                    if (isSyncingPois && overnightSpots.isEmpty()) {
                        item {
                            androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_henter_data_202),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                            }
                        }
                    } else if (overnightSpots.isEmpty()) {
                        item {
                            androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_ingen_overnatningssteder_reg_204),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                            }
                        }
                    } else {
                        items(overnightSpots, key = { it.id }) { spot ->
                            androidx.compose.foundation.layout.Box(Modifier.animateItem()) {
                            OvernightSpotCard(spot = spot)
                            }
                        }
                    }
                    trailAccommodationItems(accommodations)
                }

                2 -> {
                    val combinedPois = (waterAndToilets + shops).sortedBy { it.kmOnRoute }
                    if (isSyncingPois && combinedPois.isEmpty()) {
                        item {
                            androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_henter_data_202),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                            }
                        }
                    } else if (combinedPois.isEmpty()) {
                        item {
                            androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_ingen_vandposter_eller_butik_205),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                            }
                        }
                    } else {
                        items(combinedPois, key = { it.id }) { poi ->
                            androidx.compose.foundation.layout.Box(Modifier.animateItem()) {
                            PoiItemCard(poi = poi)
                            }
                        }
                    }
                    trailFoodAndLikelyWaterItems(foodPlaces, likelyWater, likelyWaterInLongestGap)
                }

                3 -> {
                    item {
                        androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                        val appLocale = com.example.ui.components.rememberAppLocale()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_vejrudsigt_open_meteo_206),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            WeatherForecastCard(
                                title = stringResource(R.string.trail_detail_weather_start_fmt, points.firstOrNull()?.let { "km 0" } ?: ""),
                                weather = weatherStart
                            )

                            WeatherForecastCard(
                                title = stringResource(R.string.trail_detail_weather_end_fmt, points.lastOrNull()?.let { "km ${String.format(appLocale, "%.1f", totalKm)}" } ?: ""),
                                weather = weatherEnd
                            )

                            tideInfo?.let { TrailTideCard(info = it) }
                        }
                        }
                    }
                }

                4 -> {
                    item {
                        androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                        TrailStartEndTransportCard(
                            startPoint = points.firstOrNull(),
                            trailName = t.name,
                            nearestStartTransport = nearestStartTransport,
                            nearestEndTransport = nearestEndTransport,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        }
                    }
                    if (transports.isEmpty()) {
                        item {
                            androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                            Text(
                                text = stringResource(R.string.ui_traildetailscreen_ingen_togstationer_eller_f_r_207),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                            }
                        }
                    } else {
                        val visibleTransports = if (showAllTransportStops || transports.size <= 8) {
                            transports
                        } else {
                            transports.take(8)
                        }
                        items(visibleTransports, key = { it.id }) { trans ->
                            androidx.compose.foundation.layout.Box(Modifier.animateItem()) {
                            PoiItemCard(poi = trans)
                            }
                        }
                        if (!showAllTransportStops && transports.size > 8) {
                            item(key = "transport_show_all_stops_row") {
                                androidx.compose.foundation.layout.Box(Modifier.graphicsLayer { alpha = tabFade.value }) {
                                Card(
                                    shape = com.example.ui.theme.TileShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .clickable { showAllTransportStops = true }
                                        .testTag("transport_show_all_stops_row")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.trail_transport_show_all_stops_fmt,
                                                transports.size
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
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

        // Fixed Bottom Bar with "Start nu" next to "Planlæg tur"
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onPlanTrip(trailId) },
                    shape = com.example.ui.theme.CardShape,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("plan_trip_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_plan_trip),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        viewModel.startTrailNow(onPlanCreated = {})
                    },
                    shape = com.example.ui.theme.CardShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("start_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.trail_detail_start_now),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        startNowStatusMessage?.let { statusMsg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_now_status_message")
                )
                Spacer(modifier = Modifier.width(8.dp))
                androidx.compose.material3.TextButton(
                    onClick = { onPlanTrip(trailId) },
                    modifier = Modifier.testTag("start_now_pick_another_start_button")
                ) {
                    Text(
                        text = stringResource(R.string.trail_detail_pick_another_start),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

