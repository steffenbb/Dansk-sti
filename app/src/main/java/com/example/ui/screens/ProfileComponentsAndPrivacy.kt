package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Surface
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Place
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Copyright
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.CardShape
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.MinTouchTargetSize
import com.example.ui.theme.Spacing
import com.example.ui.theme.TabularBodyStyle
import com.example.ui.theme.TabularLabelStyle
import com.example.ui.viewmodel.BRouterDataState
import java.util.Locale

@Composable
internal fun ProfileSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.s4)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Spacing.s3))
            content()
        }
    }
}

@Composable
internal fun ProfileStatisticsSectionCard(
    stats: com.example.util.HikingStatisticsSummary,
    locale: Locale,
    onExploreTrails: () -> Unit = {}
) {
    // UX batch 1: a new user sees an invitation, not a card of zeros; the stats appear after the first walk
    if (stats.totalKmWalked <= 0.0 && stats.hikingDaysCount == 0 && stats.completedTrails.isEmpty()) {
        ProfileFirstTripCard(onExploreTrails = onExploreTrails)
        return
    }
    ProfileSectionCard(title = stringResource(R.string.profile_section_my_statistics)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_statistics_card"),
            verticalArrangement = Arrangement.spacedBy(Spacing.s3)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_stats_total_km_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(
                            R.string.profile_stats_km_value_fmt,
                            String.format(locale, "%.1f", com.example.ui.theme.countUp(stats.totalKmWalked))
                        ),
                        style = TabularBodyStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("profile_stats_total_km")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_stats_hiking_days_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = com.example.ui.theme.countUp(stats.hikingDaysCount).toString(),
                        style = TabularBodyStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("profile_stats_hiking_days")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_stats_total_ascent_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val ascentStr = stats.totalAscentMeters?.let { "+${com.example.ui.theme.countUp(it.toInt())} m" } ?: "—"
                    Text(
                        text = ascentStr,
                        style = TabularBodyStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("profile_stats_total_ascent")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = stringResource(R.string.profile_stats_completed_trails_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (stats.completedTrails.isEmpty()) {
                Text(
                    text = stringResource(R.string.profile_stats_no_completed_trails),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("profile_stats_completed_trails_empty")
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.s1),
                    modifier = Modifier.testTag("profile_stats_completed_trails_list")
                ) {
                    stats.completedTrails.forEach { trail ->
                        val dateText = com.example.ui.components.formatDownloadedDateDanish(
                            trail.completedAtMillis,
                            locale
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_stats_completed_trail_${trail.trailId}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f).padding(end = Spacing.s2)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = DanskStiTheme.colors.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(Spacing.s2))
                                Text(
                                    text = trail.trailName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    BackHandler {
        onBack()
    }

    // Polish P4: each service leads with what it is used for; the host names follow as small print
    val services = listOf(
        PrivacyService(Icons.Rounded.Route, stringResource(R.string.privacy_service_brouter_purpose), stringResource(R.string.privacy_service_brouter_title), stringResource(R.string.privacy_service_brouter_desc)),
        PrivacyService(Icons.Rounded.Place, stringResource(R.string.privacy_service_overpass_purpose), stringResource(R.string.privacy_service_overpass_title), stringResource(R.string.privacy_service_overpass_desc)),
        PrivacyService(Icons.Rounded.WbSunny, stringResource(R.string.privacy_service_openmeteo_purpose), stringResource(R.string.privacy_service_openmeteo_title), stringResource(R.string.privacy_service_openmeteo_desc)),
        PrivacyService(Icons.Rounded.Map, stringResource(R.string.privacy_service_dataforsyningen_purpose), stringResource(R.string.privacy_service_dataforsyningen_title), stringResource(R.string.privacy_service_dataforsyningen_desc)),
        PrivacyService(Icons.Rounded.Layers, stringResource(R.string.privacy_service_tiles_purpose), stringResource(R.string.privacy_service_tiles_title), stringResource(R.string.privacy_service_tiles_desc)),
        PrivacyService(Icons.Rounded.PhotoCamera, stringResource(R.string.privacy_service_wikimedia_purpose), stringResource(R.string.privacy_service_wikimedia_title), stringResource(R.string.privacy_service_wikimedia_desc))
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize().testTag("privacy_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.privacy_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.privacy_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .navigationBarsPadding()
                .imePadding()
                .testTag("privacy_screen_list"),
            contentPadding = PaddingValues(Spacing.s4),
            verticalArrangement = Arrangement.spacedBy(Spacing.s3)
        ) {
            item {
                Card(
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("privacy_no_tracking_card")
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.s4),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s2)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PrivacyTip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.s2))
                            Text(
                                text = stringResource(R.string.privacy_no_tracking_headline),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = stringResource(R.string.privacy_no_tracking_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.privacy_services_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = Spacing.s2)
                )
                Spacer(modifier = Modifier.height(Spacing.s1))
                Text(
                    text = stringResource(R.string.privacy_services_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(services.size) { index ->
                val service = services[index]
                val serviceName = service.host
                val serviceDesc = service.description
                Card(
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("privacy_service_card_$index")
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.s4),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s1)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(service.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(Spacing.s3))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = service.purpose,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = serviceName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = serviceDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val overpassTitle = stringResource(R.string.privacy_service_overpass_title)
                        if (serviceName == overpassTitle || serviceName.contains("Overpass", ignoreCase = true) || serviceDesc.contains("https://private.coffee/legal.html")) {
                            Spacer(modifier = Modifier.height(Spacing.s1))
                            androidx.compose.material3.FilledTonalButton(
                                onClick = {
                                    runCatching {
                                        val intent = android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse("https://private.coffee/legal.html")
                                        )
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier.testTag("privacy_private_coffee_legal_link")
                            ) {
                                Text(text = "https://private.coffee/legal.html")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProfileStorageSectionCard(
    downloadedTrailsCount: Int,
    totalOfflineMapsMb: Double,
    brouterState: BRouterDataState,
    brouterDownloadedMb: Double,
    brouterTotalMb: Double,
    downloadWifiOnly: Boolean,
    onSetDownloadWifiOnly: (Boolean) -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onDownloadBrouter: () -> Unit,
    onClearCache: () -> Unit,
    cacheClearedMessage: String?
) {
    val appLocale = com.example.ui.components.rememberAppLocale()
    ProfileSectionCard(title = stringResource(R.string.profile_section_storage)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .clickable(onClick = onOpenOfflineMaps)
                .testTag("profile_offline_maps_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Column {
                    Text(
                        text = stringResource(R.string.storage_offline_maps),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.storage_saved_routes_count_format, downloadedTrailsCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = String.format(appLocale, "%.1f MB", totalOfflineMapsMb),
                style = TabularBodyStyle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("profile_offline_maps_size")
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s2),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.downloads_wifi_only),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = downloadWifiOnly,
                thumbContent = com.example.ui.components.switchThumbIcon(downloadWifiOnly),
                onCheckedChange = com.example.ui.components.hapticToggle(onSetDownloadWifiOnly),
                modifier = Modifier.testTag("profile_download_wifi_only_switch")
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s3),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Column {
                    Text(
                        text = stringResource(R.string.storage_routing_data),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val statusSub = if (brouterState.isAllDownloaded) {
                        stringResource(R.string.storage_routing_all_downloaded)
                    } else {
                        stringResource(
                            R.string.storage_routing_segments_format,
                            brouterState.downloadedSegments.size,
                            brouterState.segments.size
                        )
                    }
                    Text(
                        text = statusSub,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = String.format(
                    appLocale,
                    "%.1f / %.0f MB",
                    brouterDownloadedMb,
                    brouterTotalMb
                ),
                style = TabularLabelStyle,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("profile_routing_data_size")
            )
        }

        if (brouterState.isDownloading) {
            Spacer(modifier = Modifier.height(Spacing.s2))
            LinearProgressIndicator(
                progress = com.example.ui.theme.smoothProgress((brouterState.progressPercent / 100f).coerceIn(0f, 1f)),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Spacer(modifier = Modifier.height(Spacing.s2))
            androidx.compose.material3.FilledTonalButton(
                onClick = onDownloadBrouter,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTargetSize)
                    .testTag("profile_download_brouter_button")
            ) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(Spacing.s2))
                Text(
                    text = if (brouterState.isAllDownloaded) {
                        stringResource(R.string.storage_routing_update)
                    } else {
                        stringResource(R.string.storage_routing_download)
                    }
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s3),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        androidx.compose.material3.FilledTonalButton(
            onClick = onClearCache,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .testTag("profile_clear_cache_button")
        ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(Spacing.s2))
            Text(text = stringResource(R.string.storage_clear_cache))
        }

        cacheClearedMessage?.let { msg ->
            Spacer(modifier = Modifier.height(Spacing.s2))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("profile_cache_cleared_text")
            )
        }
    }
}

@Composable
internal fun ProfileAboutSectionCard(
    onOpenHowToGuide: () -> Unit = {},
    onOpenCredits: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    ProfileSectionCard(title = stringResource(R.string.profile_section_about)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .clickable(onClick = onOpenHowToGuide)
                .testTag("profile_how_to_guide_button"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Column {
                    Text(
                        text = stringResource(R.string.how_to_guide_row_title),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.how_to_guide_row_subtitle),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.how_to_guide_row_title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s2),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .testTag("profile_about_app_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Text(
                    text = stringResource(R.string.ui_profilescreen_dansk_sti_v_100, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s2),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .clickable(onClick = onOpenCredits)
                .testTag("profile_data_credits_button"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.Copyright,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Text(
                    text = stringResource(R.string.about_data_credits),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.about_data_credits),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = Spacing.s2),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTargetSize)
                .clickable(onClick = onOpenPrivacy)
                .testTag("profile_privacy_button"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s2))
                Text(
                    text = stringResource(R.string.about_privacy),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.about_privacy),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}




/** Shown on Profil until the first recorded walk (UX batch 1). */
@Composable
internal fun ProfileFirstTripCard(onExploreTrails: () -> Unit) {
    androidx.compose.material3.Card(
        shape = com.example.ui.theme.CardShape,
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().testTag("profile_first_trip_card")
    ) {
        Column(modifier = Modifier.padding(Spacing.s4), verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
            Text(
                text = stringResource(R.string.profile_first_trip_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = stringResource(R.string.profile_first_trip_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            androidx.compose.material3.Button(
                onClick = onExploreTrails,
                shape = com.example.ui.theme.TileShape,
                modifier = Modifier.testTag("profile_first_trip_explore_button")
            ) {
                Text(stringResource(R.string.profile_first_trip_action))
            }
        }
    }
}
