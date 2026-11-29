package com.example.ui.screens

import com.example.ui.theme.stiHeading
import androidx.compose.foundation.horizontalScroll
import com.example.ui.theme.horizontalFadingEdges
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.hapticClick
import com.example.ui.theme.Spacing
import com.example.ui.viewmodel.ExploreViewModel
import com.example.ui.viewmodel.LengthFilter
import com.example.ui.viewmodel.TrailSort

private val REGIONS = listOf("Alle", "Jylland", "Fyn & Øerne", "Sjælland & Lolland-Falster", "Bornholm")

/** Number of active filters in the Filtre sheet. */
internal fun activeSheetFilterCount(flerdages: Boolean, shelters: Boolean, friTeltning: Boolean): Int =
    listOf(flerdages, shelters, friTeltning).count { it }

@Composable
private fun sortLabel(sort: TrailSort): String = stringResource(
    when (sort) {
        TrailSort.STANDARD -> R.string.explore_sort_standard
        TrailSort.NEAREST -> R.string.explore_sort_nearest
        TrailSort.SHORTEST -> R.string.explore_sort_shortest
        TrailSort.LONGEST -> R.string.explore_sort_longest
        TrailSort.MOST_SHELTERS -> R.string.explore_sort_most_shelters
        TrailSort.NAME -> R.string.explore_sort_name
    }
)

/**
 * Udforsk's filter row (UX batch 3): Region and Længde stay as chips, the rest of the filters
 * live behind "Filtre (n)" with Nulstil, plus a sort menu and "Tæt på dig". A place picked with
 * "Ruter nær …" in search shows as a removable chip.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreFilterRow(
    viewModel: ExploreViewModel,
    showNearbySheet: Boolean,
    hasLocation: Boolean,
    resultCount: Int,
    onNearMe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedRegion by viewModel.selectedRegion.collectAsState()
    val lengthFilter by viewModel.lengthFilter.collectAsState()
    val flerdagesOnly by viewModel.flerdagesOnly.collectAsState()
    val sheltersUndervejs by viewModel.sheltersUndervejs.collectAsState()
    val friTeltningOnly by viewModel.friTeltningOnly.collectAsState()
    val trailSort by viewModel.trailSort.collectAsState()
    val sortPlace by viewModel.sortPlace.collectAsState()
    var showRegionMenu by remember { mutableStateOf(false) }
    var showLengthMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val sheetCount = activeSheetFilterCount(flerdagesOnly, sheltersUndervejs, friTeltningOnly)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    // Polish P2: the row fades out at the edge it can scroll towards
    val filterScroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalFadingEdges(filterScroll)
            .horizontalScroll(filterScroll)
            .padding(horizontal = Spacing.s4, vertical = Spacing.s2),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        sortPlace?.name?.let { placeName ->
            InputChip(
                selected = true,
                onClick = hapticClick { viewModel.clearSortPlace() },
                label = { Text(stringResource(R.string.explore_near_place_fmt, placeName), style = MaterialTheme.typography.labelMedium) },
                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.explore_near_place_clear_cd), modifier = Modifier.size(16.dp)) },
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("explore_near_place_chip")
            )
        }

        Box {
            val hasRegion = selectedRegion != null && selectedRegion != "Alle"
            FilterChip(
                selected = hasRegion,
                border = com.example.ui.components.StiChips.border(hasRegion),
                onClick = hapticClick { showRegionMenu = true },
                label = { Text(if (hasRegion) selectedRegion!! else stringResource(R.string.explore_filter_region), style = MaterialTheme.typography.labelMedium) },
                trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = chipColors,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("filter_chip_region")
            )
            DropdownMenu(expanded = showRegionMenu, onDismissRequest = { showRegionMenu = false }) {
                REGIONS.forEach { reg ->
                    DropdownMenuItem(
                        // Polish P4: "Alle" is the key for no region; it is shown in the app's language
                        text = { Text(if (reg == "Alle") stringResource(R.string.explore_overnight_all) else reg) },
                        onClick = {
                            viewModel.setSelectedRegion(if (reg == "Alle") null else reg)
                            showRegionMenu = false
                        },
                        modifier = Modifier.testTag("filter_region_${reg.lowercase()}")
                    )
                }
            }
        }

        Box {
            val hasLength = lengthFilter != LengthFilter.ALL
            FilterChip(
                selected = hasLength,
                border = com.example.ui.components.StiChips.border(hasLength),
                onClick = hapticClick { showLengthMenu = true },
                label = { Text(if (hasLength) lengthFilter.label else stringResource(R.string.explore_filter_length), style = MaterialTheme.typography.labelMedium) },
                trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = chipColors,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("filter_chip_length")
            )
            DropdownMenu(expanded = showLengthMenu, onDismissRequest = { showLengthMenu = false }) {
                LengthFilter.values().forEach { lf ->
                    DropdownMenuItem(
                        text = { Text(lf.label) },
                        onClick = {
                            viewModel.setLengthFilter(lf)
                            showLengthMenu = false
                        }
                    )
                }
            }
        }

        FilterChip(
            selected = sheetCount > 0,
                border = com.example.ui.components.StiChips.border(sheetCount > 0),
            onClick = hapticClick { showFilterSheet = true },
            leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = {
                Text(
                    if (sheetCount > 0) stringResource(R.string.explore_filters_count_fmt, sheetCount) else stringResource(R.string.explore_filters),
                    style = MaterialTheme.typography.labelMedium
                )
            },
            colors = chipColors,
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("filter_chip_more")
        )

        Box {
            FilterChip(
                selected = trailSort != TrailSort.STANDARD,
                border = com.example.ui.components.StiChips.border(trailSort != TrailSort.STANDARD),
                onClick = hapticClick { showSortMenu = true },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(sortLabel(trailSort), style = MaterialTheme.typography.labelMedium) },
                trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = chipColors,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("filter_chip_sort")
            )
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                TrailSort.values().forEach { option ->
                    // "Nærmest" needs a location or a searched place
                    val enabled = option != TrailSort.NEAREST || hasLocation || sortPlace != null
                    DropdownMenuItem(
                        text = { Text(sortLabel(option)) },
                        enabled = enabled,
                        leadingIcon = if (option == trailSort) {
                            { Icon(Icons.Rounded.Check, contentDescription = null) }
                        } else null,
                        onClick = {
                            viewModel.setTrailSort(option)
                            showSortMenu = false
                        },
                        modifier = Modifier.testTag("sort_option_${option.name.lowercase()}")
                    )
                }
            }
        }

        FilterChip(
            selected = showNearbySheet,
                border = com.example.ui.components.StiChips.border(showNearbySheet),
            onClick = hapticClick { onNearMe() },
            leadingIcon = { Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text(stringResource(R.string.explore_section_near_you), style = MaterialTheme.typography.labelMedium) },
            colors = com.example.ui.components.StiChips.colors(),
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("near_me_button")
        )
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.s4)
                    .padding(bottom = Spacing.s4)
                    .testTag("explore_filter_sheet")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.explore_filters),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.stiHeading().weight(1f)
                    )
                    TextButton(
                        onClick = hapticClick { viewModel.resetSheetFilters() },
                        enabled = sheetCount > 0,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("explore_filter_reset")
                    ) { Text(stringResource(R.string.explore_filters_reset)) }
                }
                Spacer(modifier = Modifier.height(Spacing.s2))
                Text(stringResource(R.string.explore_filters_trip_label), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(Spacing.s2))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s2), verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                    SheetFilterChip(flerdagesOnly, R.string.explore_filter_multiday, "filter_chip_flerdages") { viewModel.toggleFlerdagesOnly() }
                }
                Spacer(modifier = Modifier.height(Spacing.s4))
                Text(stringResource(R.string.explore_filters_overnight_label), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(Spacing.s2))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s2), verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                    SheetFilterChip(sheltersUndervejs, R.string.explore_filter_shelters, "filter_chip_shelters") { viewModel.toggleSheltersUndervejs() }
                    SheetFilterChip(friTeltningOnly, R.string.explore_filter_fri_teltning, "filter_chip_fri_teltning") { viewModel.toggleFriTeltningOnly() }
                }
                Spacer(modifier = Modifier.height(Spacing.s6))
                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("explore_filter_show_results")
                ) {
                    Text(pluralStringResource(R.plurals.explore_filters_show_results, resultCount, resultCount), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SheetFilterChip(selected: Boolean, labelRes: Int, tag: String, onToggle: () -> Unit) {
    FilterChip(
        selected = selected,
                border = com.example.ui.components.StiChips.border(selected),
        onClick = hapticClick { onToggle() },
        label = { Text(stringResource(labelRes)) },
        leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else null,
        colors = com.example.ui.components.StiChips.colors(),
        modifier = Modifier.heightIn(min = 48.dp).testTag(tag)
    )
}
