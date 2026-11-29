package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.BuildConfig
import com.example.DanskStiApp
import com.example.R
import com.example.data.local.MapDarkMode
import com.example.data.local.MapThemeOverride
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.MinTouchTargetSize
import com.example.ui.theme.Spacing
import com.example.ui.theme.TabularBodyStyle
import com.example.ui.theme.TabularLabelStyle
import com.example.ui.viewmodel.OfflineViewModel
import com.example.util.DanishTtsChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt
import android.os.Build
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Watch
import com.example.ui.components.rememberAppLocale
import com.example.util.AppLanguageOption
import com.example.util.AppLocaleHelper
import com.example.util.HikingStatisticsCalculator

/**
 * Profil: "Under turen" – what happens while walking (voice guidance, watch cues, rain alerts),
 * split from "Min vandring" (UX batch 5).
 */
@Composable
internal fun ProfileDuringTripSectionCard(
    appSettings: com.example.data.local.AppSettings,
    settingsRepository: com.example.data.local.SettingsRepository,
    coroutineScope: kotlinx.coroutines.CoroutineScope
) {
    val context = LocalContext.current
    val isDanishVoiceInstalled by DanishTtsChecker.isDanishVoiceInstalled.collectAsState()
    val isUsingDanishFallbackVoice by DanishTtsChecker.isUsingDanishFallbackVoice.collectAsState()
    ProfileSectionCard(title = stringResource(R.string.profile_section_during_trip)) {
            // Stemmeguidning + Danish TTS voice check
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = Spacing.s2)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s2))
                    Text(
                        text = stringResource(R.string.profile_voice_guidance_danish),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Switch(
                    checked = appSettings.voiceGuidanceEnabled,
                    thumbContent = com.example.ui.components.switchThumbIcon(appSettings.voiceGuidanceEnabled),
                    onCheckedChange = com.example.ui.components.hapticToggle { enabled ->
                        coroutineScope.launch {
                            settingsRepository.setVoiceGuidanceEnabled(enabled)
                        }
                        if (enabled) {
                            DanishTtsChecker.checkDanishVoiceAvailability(context)
                        }
                    },
                    modifier = Modifier.testTag("profile_voice_guidance_switch")
                )
            }

            if (isDanishVoiceInstalled == false) {
                Spacer(modifier = Modifier.height(Spacing.s1))
                Text(
                    text = stringResource(R.string.profile_danish_tts_missing_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = DanskStiTheme.colors.warning,
                    modifier = Modifier.testTag("profile_danish_tts_missing_text")
                )
            } else if (isUsingDanishFallbackVoice) {
                Spacer(modifier = Modifier.height(Spacing.s1))
                Text(
                    text = stringResource(R.string.profile_tts_fallback_to_danish_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("profile_tts_fallback_note_text")
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Spacing.s2),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Part H2: Vis sving på ur
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = Spacing.s2)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Watch,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s2))
                    Text(
                        text = stringResource(R.string.profile_watch_turn_cues),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Switch(
                    checked = appSettings.watchTurnCuesEnabled,
                    thumbContent = com.example.ui.components.switchThumbIcon(appSettings.watchTurnCuesEnabled),
                    onCheckedChange = com.example.ui.components.hapticToggle { enabled ->
                        coroutineScope.launch {
                            settingsRepository.setWatchTurnCuesEnabled(enabled)
                        }
                    },
                    modifier = Modifier.testTag("profile_watch_turn_cues_switch")
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Spacing.s2),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Part E1: Regnvarsel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = Spacing.s2)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s2))
                    Text(
                        text = stringResource(R.string.profile_rain_alert),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Switch(
                    checked = appSettings.rainAlertEnabled,
                    thumbContent = com.example.ui.components.switchThumbIcon(appSettings.rainAlertEnabled),
                    onCheckedChange = com.example.ui.components.hapticToggle { enabled ->
                        coroutineScope.launch {
                            settingsRepository.setRainAlertEnabled(enabled)
                        }
                    },
                    modifier = Modifier.testTag("profile_rain_alert_switch")
                )
            }
    }
}

/**
 * Start time as chips for the common times plus "Andet…" for any allowed time, instead of a
 * slider next to chips that did the same (UX batch 5).
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun ProfileStartTimeChips(startTime: String, onSetStartTime: (String) -> Unit) {
    val common = listOf("07:00", "08:00", "09:00", "10:00")
    var showOther by remember { mutableStateOf(false) }
    val isOther = startTime !in common
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s2),
        verticalArrangement = Arrangement.spacedBy(Spacing.s1)
    ) {
        common.forEach { timeStr ->
            val selected = startTime == timeStr
            FilterChip(
                selected = selected,
                border = com.example.ui.components.StiChips.border(selected),
                onClick = com.example.ui.components.hapticClick { onSetStartTime(timeStr) },
                label = { Text(text = timeStr, style = TabularLabelStyle, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                colors = com.example.ui.components.StiChips.colors(),
                modifier = Modifier.heightIn(min = MinTouchTargetSize).testTag("profile_start_time_chip_$timeStr")
            )
        }
        Box {
            FilterChip(
                selected = isOther,
                border = com.example.ui.components.StiChips.border(isOther),
                onClick = com.example.ui.components.hapticClick { showOther = true },
                label = {
                    Text(
                        text = if (isOther) startTime else stringResource(R.string.profile_start_time_other),
                        style = TabularLabelStyle,
                        fontWeight = if (isOther) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = com.example.ui.components.StiChips.colors(),
                modifier = Modifier.heightIn(min = MinTouchTargetSize).testTag("profile_start_time_chip_other")
            )
            androidx.compose.material3.DropdownMenu(expanded = showOther, onDismissRequest = { showOther = false }) {
                com.example.data.local.HikingSettingsRanges.START_TIME_OPTIONS.forEach { option ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(option, style = TabularLabelStyle) },
                        onClick = {
                            onSetStartTime(option)
                            showOther = false
                        },
                        modifier = Modifier.testTag("profile_start_time_option_$option")
                    )
                }
            }
        }
    }
}

/**
 * "Data og lagerplads" folded into one row (UX batch 5): storage settings are rarely needed, so
 * they open in place instead of filling Profil.
 */
@Composable
internal fun ProfileDataSection(offlineCount: Int, totalMb: Double, content: @Composable () -> Unit) {
    var expanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = com.example.ui.theme.CardShape,
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = com.example.ui.components.hapticClick { expanded = !expanded })
                .testTag("profile_data_section_row")
        ) {
            Row(modifier = Modifier.padding(horizontal = Spacing.s4, vertical = Spacing.s3), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(Spacing.s3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.profile_section_storage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = androidx.compose.ui.res.pluralStringResource(
                            R.plurals.profile_data_summary, offlineCount, offlineCount,
                            String.format(com.example.ui.components.rememberAppLocale(), "%.0f", totalMb)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        androidx.compose.animation.AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = Spacing.s2)) { content() }
        }
    }
}
