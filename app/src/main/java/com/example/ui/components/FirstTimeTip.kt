package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.DanskStiApp
import com.example.R
import kotlinx.coroutines.launch

/** Ids of the contextual first-time tips (stored in settings once dismissed). */
object TipIds {
    const val TRAIL_PAGE_OFFLINE = "trail_page_offline"
    const val KORT_LAYERS = "kort_layers"
}

/**
 * A small, dismissible hint shown the first time a user reaches a screen (UX batch 2). Once the
 * user taps "OK" it is stored in settings and never shown again.
 */
@Composable
fun FirstTimeTip(
    tipId: String,
    text: String,
    modifier: Modifier = Modifier,
    visibleWhen: Boolean = true
) {
    val app = LocalContext.current.applicationContext as? DanskStiApp ?: return
    val repo = remember(app) { DanskStiApp.getSettingsRepository(app) }
    val settings by repo.settingsFlow.collectAsState(initial = repo.currentSettingsSnapshot())
    var dismissedHere by rememberSaveable(tipId) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // Only after the welcome flow, so new users aren't shown everything at once
    val show = visibleWhen && settings.hasSeenHowToGuide && !dismissedHere && tipId !in settings.seenTips

    AnimatedVisibility(
        visible = show,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            shape = com.example.ui.theme.TileShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.fillMaxWidth().testTag("first_time_tip_$tipId")
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                )
                TextButton(
                    onClick = hapticClick {
                        dismissedHere = true
                        scope.launch { repo.markTipSeen(tipId) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("first_time_tip_ok_$tipId")
                ) {
                    Text(stringResource(R.string.first_time_tip_ok))
                }
            }
        }
    }
}
