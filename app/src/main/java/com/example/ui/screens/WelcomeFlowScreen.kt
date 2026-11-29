package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Cottage
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.components.hapticClick
import kotlin.math.abs

/** Where the user likes to sleep on a trip; maps to the map's overnight layers. */
enum class OvernightChoice { SHELTER, TENT, INDOOR }

/** What the user picked in the welcome flow. [overnight] empty = keep the current map layers. */
data class WelcomeChoices(val dailyTargetKm: Double, val overnight: Set<OvernightChoice>)

/** Daily distances offered in the welcome flow (km). */
val WELCOME_DAILY_KM_OPTIONS = listOf(10, 15, 20, 25)

/** The option closest to the user's current daily target. */
internal fun nearestWelcomeDailyKm(current: Double): Int =
    WELCOME_DAILY_KM_OPTIONS.minByOrNull { abs(it - current) } ?: 15

/**
 * First-open welcome (UX batch 2): what the app does, how the user walks (daily distance and where
 * they sleep, which set the planner target and the map's overnight layers), then location.
 * Replaces showing the full how-to guide as onboarding; the guide is one tap away on the last page.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeFlowScreen(
    initialDailyTargetKm: Double,
    initialOvernight: Set<OvernightChoice>,
    onFinish: (choices: WelcomeChoices, openGuide: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var page by rememberSaveable { mutableIntStateOf(0) }
    var dailyKm by rememberSaveable { mutableDoubleStateOf(nearestWelcomeDailyKm(initialDailyTargetKm).toDouble()) }
    // Stored as names so the choice survives rotation
    var overnightNames by rememberSaveable { mutableStateOf(initialOvernight.map { it.name }) }
    val overnight: Set<OvernightChoice> = overnightNames.map { OvernightChoice.valueOf(it) }.toSet()
    val pageCount = 3

    fun hasLocation() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var locationGranted by remember { mutableStateOf(hasLocation()) }

    val finish: (Boolean) -> Unit = { openGuide -> onFinish(WelcomeChoices(dailyKm, overnight), openGuide) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        locationGranted = hasLocation()
        finish(false)
    }

    BackHandler(enabled = page > 0) { page -= 1 }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .zIndex(100f)
            // Nothing behind the welcome flow is reachable
            .pointerInput(Unit) { awaitPointerEventScope { while (true) { awaitPointerEvent() } } }
            .testTag("welcome_flow"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Step dots + skip
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).testTag("welcome_step_dots")
                ) {
                    repeat(pageCount) { idx ->
                        Surface(
                            shape = CircleShape,
                            color = if (idx <= page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(width = if (idx == page) 20.dp else 8.dp, height = 8.dp)
                        ) {}
                    }
                }
                if (page < pageCount - 1) {
                    TextButton(onClick = { finish(false) }, modifier = Modifier.testTag("welcome_skip")) {
                        Text(stringResource(R.string.welcome_skip))
                    }
                }
            }

            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut())
                },
                label = "welcome_page",
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { p ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    when (p) {
                        0 -> WelcomeIntroPage()
                        1 -> WelcomePreferencesPage(
                            dailyKm = dailyKm,
                            onDailyKm = { dailyKm = it },
                            overnight = overnight,
                            onToggleOvernight = { c -> overnightNames = (if (c in overnight) overnight - c else overnight + c).map { it.name } }
                        )
                        else -> WelcomeLocationPage(locationGranted = locationGranted)
                    }
                }
            }

            // Bottom actions
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                when (page) {
                    0, 1 -> Button(
                        onClick = hapticClick { page += 1 },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("welcome_next")
                    ) {
                        Text(
                            stringResource(if (page == 0) R.string.welcome_start else R.string.welcome_next),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    else -> {
                        if (locationGranted) {
                            Button(
                                onClick = hapticClick { finish(false) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("welcome_finish")
                            ) { Text(stringResource(R.string.welcome_start), fontWeight = FontWeight.Bold) }
                        } else {
                            Button(
                                onClick = hapticClick {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("welcome_allow_location")
                            ) { Text(stringResource(R.string.welcome_location_allow), fontWeight = FontWeight.Bold) }
                            TextButton(
                                onClick = { finish(false) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("welcome_location_not_now")
                            ) { Text(stringResource(R.string.welcome_location_not_now)) }
                        }
                        TextButton(
                            onClick = { finish(true) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("welcome_open_guide")
                        ) { Text(stringResource(R.string.welcome_open_guide)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeIntroPage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(96.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Hiking, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(52.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("welcome_title")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            WelcomePoint(Icons.Outlined.Route, stringResource(R.string.welcome_point_trails))
            WelcomePoint(Icons.Outlined.Cottage, stringResource(R.string.welcome_point_overnight))
            WelcomePoint(Icons.Outlined.CloudOff, stringResource(R.string.welcome_point_offline))
        }
    }
}

@Composable
private fun WelcomePoint(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = com.example.ui.theme.TileShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomePreferencesPage(
    dailyKm: Double,
    onDailyKm: (Double) -> Unit,
    overnight: Set<OvernightChoice>,
    onToggleOvernight: (OvernightChoice) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.welcome_prefs_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.welcome_prefs_daily_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WELCOME_DAILY_KM_OPTIONS.forEach { km ->
                val selected = dailyKm.toInt() == km
                FilterChip(
                    selected = selected,
                border = com.example.ui.components.StiChips.border(selected),
                colors = com.example.ui.components.StiChips.colors(),
                    onClick = hapticClick { onDailyKm(km.toDouble()) },
                    label = { Text(stringResource(R.string.welcome_km_chip_fmt, km)) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("welcome_daily_km_$km")
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.welcome_prefs_overnight_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                OvernightChoice.SHELTER to R.string.welcome_overnight_shelter,
                OvernightChoice.TENT to R.string.welcome_overnight_tent,
                OvernightChoice.INDOOR to R.string.welcome_overnight_indoor
            ).forEach { (choice, label) ->
                val selected = choice in overnight
                FilterChip(
                    selected = selected,
                border = com.example.ui.components.StiChips.border(selected),
                colors = com.example.ui.components.StiChips.colors(),
                    onClick = hapticClick { onToggleOvernight(choice) },
                    label = { Text(stringResource(label)) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("welcome_overnight_${choice.name.lowercase()}")
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(R.string.welcome_prefs_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WelcomeLocationPage(locationGranted: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(96.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(48.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            stringResource(R.string.welcome_location_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(if (locationGranted) R.string.welcome_location_granted else R.string.welcome_location_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("welcome_location_text")
        )
    }
}
