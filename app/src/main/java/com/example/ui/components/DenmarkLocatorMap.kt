package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.GeoPointDto
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/**
 * Denmark's coastline for small locator maps (UX batch 3), from the bundled
 * `catalogue/denmark_outline.json`: Natural Earth 1:50m countries (public domain), simplified.
 */
object DenmarkOutline {
    private const val ASSET_PATH = "catalogue/denmark_outline.json"

    // Bounds of the outline incl. Bornholm (lon/lat)
    const val WEST = 8.0
    const val EAST = 15.25
    const val SOUTH = 54.55
    const val NORTH = 57.8

    @Volatile
    private var cache: List<List<Pair<Double, Double>>>? = null

    /** Polygons as (lon, lat) rings; empty if the asset can't be read. */
    fun polygons(context: Context): List<List<Pair<Double, Double>>> {
        cache?.let { return it }
        val parsed = runCatching {
            context.applicationContext.assets.open(ASSET_PATH).bufferedReader().use { parse(it.readText()) }
        }.getOrDefault(emptyList())
        cache = parsed
        return parsed
    }

    internal fun parse(json: String): List<List<Pair<Double, Double>>> {
        val root = org.json.JSONObject(json)
        val polys = root.optJSONArray("polygons") ?: return emptyList()
        return (0 until polys.length()).mapNotNull { i ->
            val ring = polys.optJSONArray(i) ?: return@mapNotNull null
            (0 until ring.length()).mapNotNull { j ->
                val p = ring.optJSONArray(j) ?: return@mapNotNull null
                p.optDouble(0) to p.optDouble(1)
            }.takeIf { it.size >= 3 }
        }
    }
}

/**
 * A small map of Denmark with the trail highlighted: its route when downloaded, else its real
 * bounding box from the catalogue. Honest about where a trail is before anything is downloaded.
 */
@Composable
fun DenmarkLocatorMap(
    points: List<GeoPointDto>?,
    bboxSouth: Double?,
    bboxWest: Double?,
    bboxNorth: Double?,
    bboxEast: Double?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val polygons = remember { DenmarkOutline.polygons(context) }
    val sea = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    val land = MaterialTheme.colorScheme.surface
    val coast = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val route = remember(points) {
        points.orEmpty().filter { it.lat in 53.0..59.0 && it.lng in 7.0..16.0 }.let { valid ->
            val step = (valid.size / 200).coerceAtLeast(1)
            valid.filterIndexed { i, _ -> i % step == 0 || i == valid.lastIndex }
        }
    }

    Canvas(modifier = modifier.background(sea)) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        // Equirectangular with longitude scaled by cos(latitude) so Denmark keeps its shape
        val k = cos(Math.toRadians((DenmarkOutline.SOUTH + DenmarkOutline.NORTH) / 2))
        val geoW = (DenmarkOutline.EAST - DenmarkOutline.WEST) * k
        val geoH = DenmarkOutline.NORTH - DenmarkOutline.SOUTH
        val pad = 0.08f * min(w, h)
        val scale = min((w - 2 * pad) / geoW, (h - 2 * pad) / geoH).toFloat()
        val offX = (w - geoW.toFloat() * scale) / 2f
        val offY = (h - geoH.toFloat() * scale) / 2f
        fun project(lon: Double, lat: Double) = Offset(
            offX + ((lon - DenmarkOutline.WEST) * k).toFloat() * scale,
            offY + (DenmarkOutline.NORTH - lat).toFloat() * scale
        )

        polygons.forEach { ring ->
            val path = Path()
            ring.forEachIndexed { i, (lon, lat) ->
                val o = project(lon, lat)
                if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
            }
            path.close()
            drawPath(path, land)
            drawPath(path, coast, style = Stroke(width = 1.dp.toPx()))
        }

        if (route.size >= 2) {
            val path = Path()
            route.forEachIndexed { i, p ->
                val o = project(p.lng, p.lat)
                if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
            }
            drawPath(path, accent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        } else if (bboxSouth != null && bboxWest != null && bboxNorth != null && bboxEast != null) {
            val a = project(bboxWest, bboxNorth)
            val b = project(bboxEast, bboxSouth)
            // Keep tiny trails visible
            val minSide = 10.dp.toPx()
            val cx = (a.x + b.x) / 2f
            val cy = (a.y + b.y) / 2f
            val rw = max(b.x - a.x, minSide)
            val rh = max(b.y - a.y, minSide)
            val topLeft = Offset(cx - rw / 2f, cy - rh / 2f)
            drawRect(accent.copy(alpha = 0.22f), topLeft, Size(rw, rh))
            drawRect(accent, topLeft, Size(rw, rh), style = Stroke(width = 2.dp.toPx()))
        }
    }
}
