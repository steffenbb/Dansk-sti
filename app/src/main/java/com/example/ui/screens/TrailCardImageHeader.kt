package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.R
import com.example.data.model.GeoPointDto
import com.example.data.model.TrailEntity
import com.example.ui.navigation.trailSharedBounds

/**
 * The card's 16:9 image (UX batch 3). The Denmark locator map is always drawn underneath, so the
 * space is never empty while a photo loads or when it can't (offline); the photo fades in on top
 * with its Wikimedia credit as a small overlay that opens the Commons page.
 */
@Composable
fun TrailCardImageHeader(
    trail: TrailEntity,
    points: List<GeoPointDto>?,
    photo: com.example.data.repository.TrailPhotoInfo?,
    photoRepository: com.example.data.repository.TrailPhotoRepository,
    modifier: Modifier = Modifier,
    tagPrefix: String = "trail_card",
    /** Shared with the trail page's header (UX batch 5); null for cards that shouldn't animate. */
    sharedKey: String? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var bitmap by remember(photo?.imageUrl) { androidx.compose.runtime.mutableStateOf<android.graphics.Bitmap?>(null) }
    androidx.compose.runtime.LaunchedEffect(photo?.imageUrl) {
        if (photo != null) bitmap = photoRepository.loadOrFetchPhotoBitmap(photo.imageUrl)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .trailSharedBounds(sharedKey)
            .aspectRatio(16f / 9f)
            .testTag("${tagPrefix}_image_${trail.id}")
    ) {
        com.example.ui.components.DenmarkLocatorMap(
            points = points,
            bboxSouth = trail.bboxSouth,
            bboxWest = trail.bboxWest,
            bboxNorth = trail.bboxNorth,
            bboxEast = trail.bboxEast,
            modifier = Modifier.matchParentSize().testTag("${tagPrefix}_locator_${trail.id}")
        )
        val bmp = bitmap
        androidx.compose.animation.AnimatedVisibility(
            visible = bmp != null && photo != null,
            enter = androidx.compose.animation.fadeIn(com.example.ui.theme.Motion.enter()),
            exit = androidx.compose.animation.fadeOut(com.example.ui.theme.Motion.exit()),
            modifier = Modifier.matchParentSize()
        ) {
            if (bmp != null && photo != null) {
                Box(modifier = Modifier.fillMaxSize().testTag("${tagPrefix}_photo_header_${trail.id}")) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = photo.title,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Style batch S5: a soft gradient instead of a grey box behind the credit
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .fillMaxHeight(0.42f)
                            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(androidx.compose.ui.graphics.Color.Transparent, MaterialTheme.colorScheme.scrim.copy(alpha = com.example.ui.theme.Alpha.Scrim))))
                    )
                    Surface(
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = com.example.ui.theme.DanskStiTheme.colors.onPhotoScrim,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .clickable {
                                try {
                                    context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, photo.commonsPageUrl.toUri()))
                                } catch (_: Exception) {
                                    com.example.ui.components.AppMessages.show(context.getString(R.string.toast_no_app_for_link))
                                }
                            }
                            .testTag("${tagPrefix}_photo_attribution_${trail.id}")
                    ) {
                        Text(
                            text = stringResource(R.string.trail_photo_attribution_fmt, photo.author, photo.license),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
