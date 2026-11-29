package com.example.ui.screens

import com.example.ui.theme.springClickable
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wc
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.NearestPoiCategory
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.*
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun RouteBuilderFeatureDialogsHost(
    uiState: RouteBuilderState,
    viewModel: RouteBuilderViewModel,
    context: Context,
    mapViewInstance: MapView?,
    customWpName: String,
    onCustomWpNameChange: (String) -> Unit,
    customWpNote: String,
    onCustomWpNoteChange: (String) -> Unit,
    customWpPhotoPath: String?,
    onCustomWpPhotoPathChange: (String?) -> Unit,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    availableHeightDp: Float? = null
) {
    val danskStiColors = DanskStiTheme.colors
    val configuration = LocalConfiguration.current
    val realAvailableHeightDp = (availableHeightDp ?: configuration.screenHeightDp.takeIf { it > 0 }?.toFloat() ?: 640f)
        .coerceAtLeast(240f)
    val overnightPickerMaxHeight = (realAvailableHeightDp * 0.50f).dp

    if (uiState.showTripSettingsSheet) {
        TripSettingsDialog(
            uiState = uiState,
            onUpdateSettings = { pace, dailyKm, maxDetourKm, startTimeStr, startEpochMs, pref ->
                val parsedPref = try {
                    com.example.data.model.OvernightType.valueOf(pref)
                } catch (_: Exception) {
                    com.example.data.model.OvernightType.BOTH
                }
                viewModel.updateTripSettings(
                    paceKmh = pace,
                    dailyTargetKm = dailyKm,
                    startDateMillis = startEpochMs,
                    startTimeStr = startTimeStr,
                    maxDetourKm = maxDetourKm,
                    overnightPreference = parsedPref
                )
            },
            onDismiss = { viewModel.dismissTripSettingsSheet() }
        )
    }

    if (uiState.showOvernightDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissOvernightDialog() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.NightShelter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.ui_routebuilderscreen_v_lg_overnatningssted_134), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                if (uiState.overnightCandidatesByDay.isEmpty()) {
                    Text(stringResource(R.string.ui_routebuilderscreen_ingen_overnatningssteder_fun_135), style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = overnightPickerMaxHeight),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        uiState.overnightCandidatesByDay.forEach { (day, candidates) ->
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = com.example.ui.theme.Alpha.Tint),
                                    shape = com.example.ui.theme.ChipShape,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.ui_routebuilderscreen_dag_ca_km_m_l_136, day, day * 15),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            items(candidates) { cand ->
                                Card(
                                    shape = com.example.ui.theme.TileShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .springClickable(pressedScale = 0.98f) { viewModel.insertOvernightCandidate(cand) }
                                        .testTag("candidate_${cand.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 44.dp)
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cand.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                            val typeLabel = if (cand.type == "FRI_TELTNING") "Fri teltning" else "Shelter"
                                            Text(
                                                text = stringResource(R.string.ui_routebuilderscreen_km_m_omvej_137, typeLabel, String.format(Locale.US, "%.1f", cand.walkKm), cand.detourMeters.toInt()),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                if (cand.hasWaterNearby) {
                                                    com.example.ui.components.IconLabel(Icons.Rounded.WaterDrop, stringResource(R.string.ui_routebuilderscreen_vand_138), color = danskStiColors.water)
                                                }
                                                if (cand.hasToiletNearby) {
                                                    com.example.ui.components.IconLabel(Icons.Rounded.Wc, stringResource(R.string.ui_routebuilderscreen_toilet_139), color = MaterialTheme.colorScheme.primary)
                                                }
                                                if (cand.bookingRequired) {
                                                    com.example.ui.components.IconLabel(Icons.Rounded.EventAvailable, stringResource(R.string.ui_routebuilderscreen_booking_140), color = danskStiColors.warning)
                                                } else {
                                                    com.example.ui.components.IconLabel(Icons.Rounded.CheckCircle, stringResource(R.string.ui_routebuilderscreen_fri_afbenyttelse_141), color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        }
                                        Button(
                                            onClick = { viewModel.insertOvernightCandidate(cand) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Text(stringResource(R.string.ui_routebuilderscreen_v_lg_132), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { viewModel.dismissOvernightDialog() }) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        )
    }

    if (uiState.showRundturDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissRundturDialog() },
            icon = {
                Icon(
                    Icons.Rounded.Loop,
                    contentDescription = null,
                    tint = danskStiColors.plannedRoute,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(stringResource(R.string.ui_routebuilderscreen_gener_r_rundtur_142), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ui_routebuilderscreen_v_lg_nsket_rutedistance_5_60_143),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ui_routebuilderscreen_m_ll_ngde_km_144, uiState.rundturTargetKm.toInt()),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(10.0, 15.0, 20.0, 30.0).forEach { kmVal ->
                                androidx.compose.material3.FilledTonalButton(
                                    onClick = { viewModel.setRundturTargetKm(kmVal) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Text(stringResource(R.string.ui_routebuilderscreen_k_145, kmVal.toInt()), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Slider(
                        value = uiState.rundturTargetKm.toFloat(),
                        onValueChange = { viewModel.setRundturTargetKm(it.toDouble()) },
                        valueRange = 5f..60f,
                        steps = 54,
                        colors = SliderDefaults.colors(
                            thumbColor = danskStiColors.plannedRoute,
                            activeTrackColor = danskStiColors.plannedRoute
                        ),
                        modifier = Modifier.testTag("slider_rundtur_target_km")
                    )

                    Button(
                        onClick = {
                            val loc = getLastKnownLocation(context)
                            viewModel.generateRundtur(loc?.latitude, loc?.longitude)
                        },
                        enabled = !uiState.isGeneratingRundtur,
                        colors = ButtonDefaults.buttonColors(containerColor = danskStiColors.plannedRoute),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp)
                            .testTag("btn_generate_rundtur_action")
                    ) {
                        if (uiState.isGeneratingRundtur) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.ui_routebuilderscreen_beregner_3_rundture_146), style = MaterialTheme.typography.bodySmall)
                        } else {
                            Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.ui_routebuilderscreen_beregn_3_rundture_147), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (uiState.rundturCandidates.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.ui_routebuilderscreen_fundne_rundture_148),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall
                        )
                        uiState.rundturCandidates.forEach { candidate ->
                            Card(
                                shape = com.example.ui.theme.TileShape,
                                border = BorderStroke(1.dp, danskStiColors.plannedRoute.copy(alpha = 0.4f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth().testTag("candidate_card_${candidate.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = candidate.title,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = stringResource(R.string.ui_markedroutedetailsheet_km_19, String.format(Locale.GERMANY, "%.1f", candidate.actualKm)),
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = stringResource(R.string.ui_routebuilderscreen_sti_m_m_149, candidate.pathSharePct.toInt(), candidate.ascentM.toInt(), candidate.descentM.toInt()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stringResource(R.string.ui_routebuilderscreen_overnatningsmuligheder_s_150, candidate.overnightCount),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (candidate.overnightCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Button(
                                        onClick = { viewModel.applyRundtur(candidate) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 40.dp)
                                            .testTag("btn_select_rundtur_${candidate.id}")
                                    ) {
                                        Text(stringResource(R.string.ui_routebuilderscreen_v_lg_denne_rundtur_151), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { viewModel.dismissRundturDialog() }) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        )
    }

    if (uiState.showNearestPoiDialog) {
        val currentMapCenter = mapViewInstance?.mapCenter
        val origin = viewModel.resolveNearestSearchOrigin(
            mapCenterLat = currentMapCenter?.latitude,
            mapCenterLng = currentMapCenter?.longitude
        )
        AlertDialog(
            onDismissRequest = { viewModel.dismissNearestPoiDialog() },
            icon = {
                Icon(
                    Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(stringResource(R.string.ui_routebuilderscreen_rute_til_n_rmeste_152), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = com.example.ui.theme.ChipShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(origin.labelResId),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("nearest_poi_origin_label")
                        )
                    }

                    Text(
                        text = stringResource(R.string.ui_routebuilderscreen_v_lg_kategori_appen_beregner_153),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (uiState.isRoutingToNearest) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.ui_routebuilderscreen_beregner_rute_til_n_rmeste_154), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (uiState.showNearestShelterRoleChoice) {
                        Card(
                            shape = com.example.ui.theme.TileShape,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("nearest_shelter_role_choice_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.nearest_shelter_choice_title),
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = {
                                        viewModel.confirmNearestShelterRole(
                                            com.example.util.routing.WaypointRole.OVERNIGHT
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_nearest_shelter_overnight")
                                ) {
                                    Icon(Icons.Rounded.NightShelter, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.nearest_shelter_choice_overnight),
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                androidx.compose.material3.FilledTonalButton(
                                    onClick = {
                                        viewModel.confirmNearestShelterRole(
                                            com.example.util.routing.WaypointRole.VIA
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_nearest_shelter_stop")
                                ) {
                                    Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.nearest_shelter_choice_stop),
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {
                        NearestPoiCategory.values().forEach { cat ->
                            Surface(
                                shape = com.example.ui.theme.TileShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.onNearestCategorySelected(
                                            category = cat,
                                            mapCenterLat = currentMapCenter?.latitude,
                                            mapCenterLng = currentMapCenter?.longitude
                                        )
                                    }
                                    .testTag("btn_nearest_${cat.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(com.example.ui.components.StiIcons.nearestPoi(cat), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (cat) {
                                                NearestPoiCategory.SHELTER -> stringResource(R.string.nearest_poi_cat_shelter)
                                                NearestPoiCategory.WATER -> stringResource(R.string.nearest_poi_cat_water)
                                                NearestPoiCategory.TOILET -> stringResource(R.string.nearest_poi_cat_toilet)
                                                NearestPoiCategory.SHOP -> stringResource(R.string.nearest_poi_cat_shop)
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = stringResource(R.string.ui_routebuilderscreen_beregner_hurtigste_vandrerut_155),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Rounded.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { viewModel.dismissNearestPoiDialog() }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }

    if (uiState.showAddCustomWaypointDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissAddCustomWaypointDialog()
                onCustomWpNameChange("")
                onCustomWpNoteChange("")
                onCustomWpPhotoPathChange(null)
            },
            icon = {
                Icon(
                    Icons.Rounded.Place,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(stringResource(R.string.ui_routebuilderscreen_nyt_punkt_156), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val loc = uiState.pendingCustomWaypointLocation
                    if (loc != null) {
                        Text(
                            text = stringResource(R.string.ui_routebuilderscreen_position_157, String.format(Locale.US, "%.5f, %.5f", loc.lat, loc.lng)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = customWpName,
                        onValueChange = onCustomWpNameChange,
                        label = { Text(stringResource(R.string.save_point_name_label)) },
                        placeholder = { Text(stringResource(R.string.ui_routebuilderscreen_f_eks_flot_udsigtspunkt_158)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_wp_name")
                    )

                    OutlinedTextField(
                        value = customWpNote,
                        onValueChange = onCustomWpNoteChange,
                        label = { Text(stringResource(R.string.ui_routebuilderscreen_note_beskrivelse_159)) },
                        placeholder = { Text(stringResource(R.string.ui_routebuilderscreen_f_eks_b_nk_under_egetr_et_160)) },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_wp_note")
                    )

                    Text(
                        text = stringResource(R.string.ui_routebuilderscreen_foto_valgfrit_161),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (!customWpPhotoPath.isNullOrBlank() && File(customWpPhotoPath).exists()) {
                        val bitmap = com.example.ui.components.rememberPhotoThumbnail(customWpPhotoPath, maxSizePx = 640)
                        if (bitmap != null) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = stringResource(R.string.ui_routebuilderscreen_valgt_foto_162),
                                    modifier = Modifier
                                        .height(120.dp)
                                        .clip(com.example.ui.theme.ChipShape)
                                )
                            }
                        }
                        TextButton(
                            onClick = { onCustomWpPhotoPathChange(null) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(stringResource(R.string.ui_routebuilderscreen_fjern_foto_163), style = MaterialTheme.typography.labelSmall)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.FilledTonalButton(
                                onClick = onLaunchCamera,
                                modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("btn_camera_capture")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.ui_routebuilderscreen_kamera_164), style = MaterialTheme.typography.bodySmall)
                            }
                            androidx.compose.material3.FilledTonalButton(
                                onClick = onLaunchGallery,
                                modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("btn_gallery_pick")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.ui_routebuilderscreen_galleri_165), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCustomWaypoint(customWpName, customWpNote, customWpPhotoPath)
                        onCustomWpNameChange("")
                        onCustomWpNoteChange("")
                        onCustomWpPhotoPathChange(null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.testTag("btn_save_custom_wp")
                ) { Text(stringResource(R.string.save_point_dialog_title)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissAddCustomWaypointDialog()
                        onCustomWpNameChange("")
                        onCustomWpNoteChange("")
                        onCustomWpPhotoPathChange(null)
                    }
                ) { Text(stringResource(R.string.btn_cancel)) }
            }
        )
    }

    uiState.selectedCustomWaypointForDetails?.let { wp ->
        AlertDialog(
            onDismissRequest = { viewModel.selectCustomWaypointForDetails(null) },
            icon = {
                Icon(Icons.Rounded.Place, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(28.dp))
            },
            title = { Text(wp.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!wp.photoPath.isNullOrBlank()) {
                        val bitmap = com.example.ui.components.rememberPhotoThumbnail(wp.photoPath, maxSizePx = 1024)
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = wp.name,
                                modifier = Modifier.fillMaxWidth().height(160.dp).clip(com.example.ui.theme.ChipShape)
                            )
                        }
                        TextButton(
                            onClick = { viewModel.deleteCustomWaypointPhoto(wp.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("btn_delete_waypoint_photo")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.ui_routebuilderscreen_fjern_foto_163), style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (wp.note.isNotBlank()) {
                        Text(text = wp.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Text(
                        text = stringResource(R.string.ui_routebuilderscreen_position_157, String.format(Locale.US, "%.5f, %.5f", wp.lat, wp.lng)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.FilledTonalButton(
                            onClick = {
                                mapViewInstance?.controller?.animateTo(GeoPoint(wp.lat, wp.lng), 16.0, 500L)
                                viewModel.selectCustomWaypointForDetails(null)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_view_on_map), style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { viewModel.deleteCustomWaypoint(wp.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).testTag("btn_delete_custom_waypoint_dialog")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.btn_delete), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { viewModel.selectCustomWaypointForDetails(null) }) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        )
    }
}

