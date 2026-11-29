package com.example.ui.screens

import com.example.ui.theme.stiHeading
import com.example.ui.theme.springClickable
import com.example.ui.theme.bleedHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ui.theme.staggeredAppear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TrailEntity
import com.example.data.repository.CatalogueLengths
import com.example.ui.theme.CardShape
import com.example.ui.theme.Spacing
import com.example.util.GeoUtils

/** How many trails "Udvalgte ruter" shows. */
const val FEATURED_TRAIL_COUNT = 8

/**
 * The featured trails: those with bundled photos, in the photo catalogue's order, limited to
 * [FEATURED_TRAIL_COUNT] and to trails the app actually has.
 */
fun featuredTrails(all: List<TrailEntity>, photoTrailIds: List<String>): List<TrailEntity> {
    val byId = all.associateBy { it.id }
    return photoTrailIds.mapNotNull { byId[it] }.take(FEATURED_TRAIL_COUNT)
}

/**
 * "Udvalgte ruter" (UX batch 3): a horizontal row of photo cards at the top of Udforsk so the
 * first screen shows Danish landscapes. Without a connection each card shows the Denmark map.
 */
@Composable
fun FeaturedTrailsSection(
    trails: List<TrailEntity>,
    onTrailClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoRepo = remember(context) { com.example.data.repository.TrailPhotoRepository(context) }
    val locale = com.example.ui.components.rememberAppLocale()
    Column(modifier = modifier.fillMaxWidth().testTag("featured_trails_section"), verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
        Text(
            text = stringResource(R.string.explore_section_featured),
            modifier = Modifier.stiHeading(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        // Polish P2: the carousel runs to the screen edges instead of being cut at the list padding
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s3),
            contentPadding = PaddingValues(horizontal = Spacing.s4),
            modifier = Modifier.bleedHorizontally(Spacing.s4).fillMaxWidth()
        ) {
            itemsIndexed(trails, key = { _, t -> "featured_${t.id}" }) { index, trail ->
                // Bundled entries are Commons file titles, resolved (and cached) off the main thread
                var photo by remember(trail.id) { mutableStateOf<com.example.data.repository.TrailPhotoInfo?>(null) }
                LaunchedEffect(trail.id) { photo = photoRepo.getPhotosForTrail(trail.id).firstOrNull() }
                val length = remember(trail) { CatalogueLengths.lengthFor(trail, context) }
                val region = remember(trail) { GeoUtils.computeDanishRegionForTrail(trail) }
                Card(
                    shape = CardShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .staggeredAppear(index)
                        .width(240.dp)
                        .clip(CardShape)
                        .springClickable(pressedScale = 0.98f) { onTrailClick(trail.id) }
                        .testTag("featured_card_${trail.id}")
                ) {
                    TrailCardImageHeader(
                        trail = trail,
                        points = null,
                        photo = photo,
                        photoRepository = photoRepo,
                        tagPrefix = "featured_card"
                    )
                    Column(modifier = Modifier.padding(horizontal = Spacing.s3, vertical = Spacing.s2)) {
                        Text(
                            text = trail.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val km = if (length.isKnown) {
                            val n = String.format(locale, "%.0f", length.km)
                            if (length.isEstimate) stringResource(R.string.length_estimate_prefix_fmt, n) + " km" else "$n km"
                        } else null
                        Text(
                            text = listOfNotNull(km, region.ifEmpty { null }).joinToString(" · "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
