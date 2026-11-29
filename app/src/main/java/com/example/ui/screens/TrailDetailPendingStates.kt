package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.StiNotice
import com.example.ui.components.StiTone
import com.example.ui.theme.CardShape

/**
 * What a trail-page tab shows (polish P1): data that hasn't loaded yet is not the same as data
 * that doesn't exist, so "none registered" is only said once the route is known.
 */
enum class TrailTabListState { LOADING, ROUTE_PENDING, EMPTY, CONTENT }

fun trailTabListState(hasRouteData: Boolean, isSyncing: Boolean, isEmpty: Boolean): TrailTabListState = when {
    !isEmpty -> TrailTabListState.CONTENT
    isSyncing -> TrailTabListState.LOADING
    !hasRouteData -> TrailTabListState.ROUTE_PENDING
    else -> TrailTabListState.EMPTY
}

/**
 * One card in place of the route-dependent sections (surface, safety, along the way, supplies)
 * while the route hasn't been downloaded, with one action that fetches it.
 */
@Composable
internal fun TrailRouteNotLoadedCard(isFetching: Boolean, onFetchRoute: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().testTag("trail_route_not_loaded_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Route, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.trail_route_pending_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = stringResource(R.string.trail_route_pending_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilledTonalButton(
                onClick = com.example.ui.components.hapticClick { onFetchRoute() },
                enabled = !isFetching,
                modifier = Modifier.testTag("trail_route_pending_fetch_button")
            ) {
                if (isFetching) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(if (isFetching) R.string.trail_route_pending_fetching else R.string.trail_route_pending_fetch))
            }
        }
    }
}

/** A tab's message for [TrailTabListState.LOADING], [TrailTabListState.ROUTE_PENDING] or [TrailTabListState.EMPTY]. */
@Composable
internal fun TrailTabStateMessage(
    state: TrailTabListState,
    emptyText: String,
    pendingText: String,
    onFetchRoute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val padded = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    when (state) {
        TrailTabListState.LOADING -> Row(
            modifier = padded.testTag("trail_tab_loading"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.ui_traildetailscreen_henter_data_202),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TrailTabListState.ROUTE_PENDING -> StiNotice(
            tone = StiTone.INFO,
            icon = Icons.Rounded.Route,
            text = pendingText,
            modifier = padded.testTag("trail_tab_route_pending"),
            action = {
                TextButton(onClick = com.example.ui.components.hapticClick { onFetchRoute() }) {
                    Text(stringResource(R.string.trail_route_pending_fetch_short), fontWeight = FontWeight.SemiBold)
                }
            }
        )
        TrailTabListState.EMPTY -> Text(
            text = emptyText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = padded.testTag("trail_tab_empty")
        )
        TrailTabListState.CONTENT -> Unit
    }
}
