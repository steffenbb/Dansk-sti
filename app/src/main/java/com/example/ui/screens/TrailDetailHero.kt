package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.R
import com.example.data.repository.TrailPhotoInfo
import com.example.data.repository.TrailPhotoRepository

/** The trail's first photo, loaded for the page header (UX batch 5). */
class TrailHeroPhoto(val info: TrailPhotoInfo, val bitmap: Bitmap)

/** Loads the hero photo off the main thread; null until loaded, or if there is none / no connection. */
@Composable
fun rememberTrailHeroPhoto(trailId: String): State<TrailHeroPhoto?> {
    val context = LocalContext.current
    val repo = remember(context) { TrailPhotoRepository(context) }
    val state = remember(trailId) { mutableStateOf<TrailHeroPhoto?>(null) }
    LaunchedEffect(trailId) {
        val info = repo.getPhotosForTrail(trailId).firstOrNull() ?: return@LaunchedEffect
        val bmp = repo.loadOrFetchPhotoBitmap(info.imageUrl) ?: return@LaunchedEffect
        state.value = TrailHeroPhoto(info, bmp)
    }
    return state
}

/** The photo filling the header, with its Wikimedia credit as a small overlay that opens Commons. */
@Composable
fun TrailHeroImage(hero: TrailHeroPhoto, modifier: Modifier = Modifier, collapseFraction: () -> Float = { 0f }) {
    val context = LocalContext.current
    Box(modifier = modifier.fillMaxSize().testTag("trail_detail_hero_photo")) {
        Image(
            bitmap = hero.bitmap.asImageBitmap(),
            contentDescription = hero.info.title,
            contentScale = ContentScale.Crop,
            // Style batch S4: gentle parallax – the photo zooms a little and drifts as the header collapses
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val f = collapseFraction().coerceIn(0f, 1f)
                    val s = 1f + 0.08f * f
                    scaleX = s
                    scaleY = s
                    translationY = size.height * 0.12f * f
                }
        )
        // Style batch S5: soft gradients keep the back button and the credit readable without boxes
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                // Polish P5: a lighter top shade in dark mode, where the photo is already framed by dark chrome
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(MaterialTheme.colorScheme.scrim.copy(alpha = heroTopShadeAlpha(MaterialTheme.colorScheme.background.luminance() < 0.5f)), androidx.compose.ui.graphics.Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(androidx.compose.ui.graphics.Color.Transparent, MaterialTheme.colorScheme.scrim.copy(alpha = com.example.ui.theme.Alpha.Scrim))))
        )
        Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = com.example.ui.theme.DanskStiTheme.colors.onPhotoScrim,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .clickable {
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, hero.info.commonsPageUrl.toUri()))
                    } catch (_: Exception) {
                        com.example.ui.components.AppMessages.show(context.getString(R.string.toast_no_app_for_link))
                    }
                }
                .testTag("trail_detail_hero_attribution")
        ) {
            Text(
                text = stringResource(R.string.trail_photo_attribution_fmt, hero.info.author, hero.info.license),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Polish P4: a taller touch area for the credit link (≈ 36 dp)
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

/** Polish P5: the top gradient's strength – lighter in dark mode. */
fun heroTopShadeAlpha(isDark: Boolean): Float = if (isDark) 0.25f else 0.35f

/** "Kort" while the photo shows, "Foto" while the map shows. */
@Composable
fun TrailHeroToggleChip(showingPhoto: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = com.example.ui.theme.PillShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = com.example.ui.theme.Alpha.Glass),
        shadowElevation = 4.dp,
        modifier = Modifier
            .clickable(onClick = com.example.ui.components.hapticClick { onToggle() })
            .testTag("trail_detail_hero_toggle")
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (showingPhoto) Icons.Rounded.Map else Icons.Rounded.PhotoCamera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(if (showingPhoto) R.string.trail_detail_hero_show_map else R.string.trail_detail_hero_show_photo),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Collapses the trail page's header as the details scroll up and expands it again when they are
 * pulled down at the top (UX batch 5), so reading the page isn't done through a small window.
 */
class CollapsingHeaderConnection(
    private val minPx: () -> Float,
    private val maxPx: () -> Float,
    private val height: () -> Float,
    private val setHeight: (Float) -> Unit
) : NestedScrollConnection {
    private fun resize(dy: Float): Float {
        val current = height().coerceIn(minPx(), maxPx())
        val next = (current + dy).coerceIn(minPx(), maxPx())
        setHeight(next)
        return next - current
    }

    // Scrolling up: shrink the header before the list moves
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0f) Offset(0f, resize(available.y)) else Offset.Zero

    // Pulling down once the list is at its top: grow the header back
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (available.y > 0f) Offset(0f, resize(available.y)) else Offset.Zero
}
