package com.example.ui.screens

import com.example.ui.theme.stiHeading
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.formatDanishKm
import com.example.ui.components.hapticClick
import com.example.ui.components.rememberAppLocale
import com.example.ui.theme.CardShape
import com.example.ui.theme.Spacing
import com.example.ui.viewmodel.ResumableTrip
import com.example.util.OfflineDownloadManager

/**
 * "Fortsæt <rute>" at the top of Mine ture (UX batch 3): a started trip that isn't finished,
 * with the day and the distance left, and one tap to carry on.
 */
@Composable
fun ResumeTripCard(trip: ResumableTrip, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val locale = rememberAppLocale()
    val totalDays = trip.plan.targetDays.coerceAtLeast(1)
    val day = trip.progress.currentDay.coerceIn(1, totalDays)
    val remainingKm = trip.progress.remainingDistanceTripKm.coerceAtLeast(0.0)
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.fillMaxWidth().testTag("library_resume_trip_card")
    ) {
        Row(modifier = Modifier.padding(Spacing.s4), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Hiking, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(Spacing.s3))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.library_resume_title_fmt, trip.plan.trailName),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(R.string.library_resume_progress_fmt, day, totalDays, formatDanishKm(remainingKm, 0, locale)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(Spacing.s2))
            Button(
                onClick = hapticClick { onContinue() },
                modifier = Modifier.heightIn(min = 48.dp).testTag("library_resume_trip_button")
            ) { Text(stringResource(R.string.library_resume_action), fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Offline maps as one row (UX batch 3): "3 kort offline · 412 MB". Opens the offline view with
 * the BRouter data and every downloaded route.
 */
@Composable
fun OfflineSummaryRow(
    count: Int,
    totalBytes: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CardShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(CardShape)
            .clickable(onClick = hapticClick { onClick() })
            .testTag("library_tab_offline")
    ) {
        Row(modifier = Modifier.padding(horizontal = Spacing.s4, vertical = Spacing.s3), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(Spacing.s3))
            Text(
                text = if (count > 0) {
                    pluralStringResource(R.plurals.library_offline_summary, count, count, OfflineDownloadManager.formatSizeMbDanish(totalBytes))
                } else {
                    stringResource(R.string.library_offline_summary_none)
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).testTag("library_offline_summary_text")
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A Mine ture group chip with its count. */
@Composable
fun LibrarySegmentChip(seg: LibrarySegment, count: Int, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = com.example.ui.theme.PillShape,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(com.example.ui.theme.PillShape)
            .clickable(onClick = hapticClick { onClick() })
            .testTag(seg.tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(seg.titleRes),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = count.toString(),
                    style = com.example.ui.theme.TabularLabelStyle,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/** A small header inside the Ture list ("Planer", "Ruter"). */
@Composable
fun LibrarySectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.stiHeading().padding(top = Spacing.s2)
    )
}

/**
 * Polish P5: the offline tab's empty state as one compact card under its own heading, so it no
 * longer stacks a full-height empty screen under the route-data card.
 */
@Composable
fun OfflineMapsEmptyCard(onExploreTrails: () -> Unit) {
    Surface(
        shape = com.example.ui.theme.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().testTag("offline_maps_empty_card")
    ) {
        Row(modifier = Modifier.padding(start = Spacing.s4, top = Spacing.s3, bottom = Spacing.s3, end = Spacing.s2), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(40.dp)) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(Spacing.s3))
            Text(
                text = stringResource(R.string.library_empty_offline_compact),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.TextButton(
                onClick = com.example.ui.components.hapticClick { onExploreTrails() },
                modifier = Modifier.testTag("empty_offline_action_button")
            ) {
                Text(stringResource(R.string.library_empty_offline_action), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            }
        }
    }
}
