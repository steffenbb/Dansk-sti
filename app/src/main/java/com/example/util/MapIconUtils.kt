package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.example.R
import java.util.concurrent.ConcurrentHashMap

object MapIconUtils {

    private val iconCache = ConcurrentHashMap<Int, Drawable>()
    private val clusterIconCache = ConcurrentHashMap<String, Drawable>()

    /**
     * Cluster count bubbles, one bitmap per number. Bounded (audit fix batch 4): panning over the
     * country creates hundreds of distinct counts, which used to stay in memory for good.
     */
    private val clusterCountCache = android.util.LruCache<Int, Drawable>(CLUSTER_COUNT_CACHE_SIZE)
    const val CLUSTER_COUNT_CACHE_SIZE = 64

    internal fun clusterCountCacheSizeForTesting(): Int = clusterCountCache.size()

    fun getShelterIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "shelter", isSelected = false)
    }

    fun getTentIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "tent", isSelected = false)
    }

    fun getToiletIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "toilet", isSelected = false)
    }

    fun getWaterIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "water", isSelected = false)
    }

    fun getStartIcon(context: Context): Drawable {
        return getCachedBitmapDrawable(context, R.drawable.ic_poi_start, 48, 48)
    }

    fun getEndIcon(context: Context): Drawable {
        return getCachedBitmapDrawable(context, R.drawable.ic_poi_end, 48, 48)
    }

    fun getResupplyIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "shop", isSelected = false)
    }

    fun getTransitIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "transit", isSelected = false)
    }

    fun getHazardIcon(context: Context): Drawable {
        return getCachedBitmapDrawable(context, R.drawable.ic_poi_hazard, 46, 46)
    }

    fun getCrosshairIcon(context: Context): Drawable {
        return getCachedBitmapDrawable(context, R.drawable.ic_poi_crosshair, 40, 40)
    }

    fun getCustomWaypointPinIcon(context: Context): Drawable {
        return getClusterPoiIcon(context, "my_point", isSelected = false)
    }

    fun getNightCampIcon(context: Context): Drawable {
        return iconCache.getOrPut(-999) {
            val density = context.resources.displayMetrics.density
            val sizePx = (52 * density).toInt().coerceAtLeast(40)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#FFF59E0B") // Vibrant Amber
                style = Paint.Style.FILL
            }
            val center = sizePx / 2f
            canvas.drawCircle(center, center, center - 2f * density, bgPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 2.5f * density
            }
            canvas.drawCircle(center, center, center - 2f * density, borderPaint)

            val shelterDrawable = ContextCompat.getDrawable(context, R.drawable.ic_poi_shelter)
            if (shelterDrawable != null) {
                val iconPadding = (10 * density).toInt()
                shelterDrawable.setBounds(iconPadding, iconPadding, sizePx - iconPadding, sizePx - iconPadding)
                shelterDrawable.draw(canvas)
            }
            BitmapDrawable(context.resources, bitmap)
        }
    }

    /**
     * Requirement B:
     * Icons 32 dp, white circle background, one colour per type; the selected marker grows to 40 dp.
     */
    fun getClusterPoiIcon(
        context: Context,
        type: String,
        isSelected: Boolean
    ): Drawable {
        val normalizedType = when (type.lowercase()) {
            "shelter" -> "shelter"
            "tent", "fri_teltning" -> "tent"
            "water", "drinking_water", "vand" -> "water"
            "toilet", "toilets" -> "toilet"
            "shop", "supermarket", "convenience", "bakery", "indkøb", "resupply" -> "shop"
            "transit", "bus_stop", "station", "ferry" -> "transit"
            "my_point", "custom", "waypoint", "mine_punkter" -> "my_point"
            "accommodation", "bed" -> "accommodation"
            else -> type.lowercase()
        }

        val cacheKey = "${normalizedType}_selected_${isSelected}"
        return clusterIconCache.getOrPut(cacheKey) {
            val density = context.resources.displayMetrics.density
            val dpSize = if (isSelected) 40 else 32
            val sizePx = (dpSize * density).toInt().coerceAtLeast(32)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val center = sizePx / 2f
            val radius = center - (if (isSelected) 3f else 1.5f) * density

            // 1. Draw white circular background with subtle shadow
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#33000000")
                style = Paint.Style.FILL
            }
            canvas.drawCircle(center, center + 1f * density, radius, shadowPaint)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.FILL
            }
            canvas.drawCircle(center, center, radius, bgPaint)

            // 2. Stroke / border
            val (iconColor, resId) = when (normalizedType) {
                "shelter" -> android.graphics.Color.parseColor("#D97706") to R.drawable.ic_poi_shelter
                "tent" -> android.graphics.Color.parseColor("#16A34A") to R.drawable.ic_poi_tent
                "water" -> android.graphics.Color.parseColor("#0288D1") to R.drawable.ic_poi_water
                "toilet" -> android.graphics.Color.parseColor("#0D9488") to R.drawable.ic_poi_toilet
                "shop" -> android.graphics.Color.parseColor("#EA580C") to R.drawable.ic_poi_resupply
                "transit" -> android.graphics.Color.parseColor("#4F46E5") to R.drawable.ic_poi_transit
                "my_point" -> android.graphics.Color.parseColor("#7B1FA2") to R.drawable.ic_poi_crosshair
                // Phase C: new OSM place types
                "cafe" -> android.graphics.Color.parseColor("#795548") to R.drawable.ic_poi_cafe
                "water_likely" -> android.graphics.Color.parseColor("#4FA3C7") to R.drawable.ic_poi_water_likely
                "firepit" -> android.graphics.Color.parseColor("#E64A19") to R.drawable.ic_poi_firepit
                "picnic" -> android.graphics.Color.parseColor("#689F38") to R.drawable.ic_poi_picnic
                "highlight" -> android.graphics.Color.parseColor("#C2185B") to R.drawable.ic_poi_highlight
                "beach" -> android.graphics.Color.parseColor("#F9A825") to R.drawable.ic_poi_beach
                "aed" -> android.graphics.Color.parseColor("#D32F2F") to R.drawable.ic_poi_aed
                "pharmacy" -> android.graphics.Color.parseColor("#2E7D32") to R.drawable.ic_poi_pharmacy
                "accommodation" -> android.graphics.Color.parseColor("#00695C") to R.drawable.ic_poi_bed
                else -> android.graphics.Color.parseColor("#4B5563") to R.drawable.ic_poi_hazard
            }

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                if (isSelected) {
                    color = iconColor
                    strokeWidth = 2.8f * density
                } else {
                    color = android.graphics.Color.parseColor("#E5E7EB") // Light grey ring
                    strokeWidth = 1.2f * density
                }
                style = Paint.Style.STROKE
            }
            canvas.drawCircle(center, center, radius, borderPaint)

            // 3. Draw colored vector glyph inside
            val iconDrawable = ContextCompat.getDrawable(context, resId)
            if (iconDrawable != null) {
                val padding = (if (isSelected) 8.5f else 6.5f) * density
                iconDrawable.setBounds(
                    padding.toInt(),
                    padding.toInt(),
                    (sizePx - padding).toInt(),
                    (sizePx - padding).toInt()
                )
                iconDrawable.colorFilter = PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_IN)
                iconDrawable.draw(canvas)
            }

            BitmapDrawable(context.resources, bitmap)
        }
    }

    /**
     * Draws a cluster count (below zoom 12) as a quiet white disc with a thin green outline and a
     * green number, so clusters don't dominate the map (UX batch 4).
     */
    fun getClusterCountDrawable(context: Context, count: Int): Drawable {
        clusterCountCache.get(count)?.let { return it }
        return run {
            val density = context.resources.displayMetrics.density
            val sizeDp = when {
                count < 10 -> 28
                count < 100 -> 32
                else -> 38
            }
            val sizePx = (sizeDp * density).toInt()
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val center = sizePx / 2f
            val radius = center - 1.5f * density
            val green = android.graphics.Color.parseColor("#2E7D32")

            // Soft shadow
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#26000000")
                style = Paint.Style.FILL
            }
            canvas.drawCircle(center, center + 1f * density, radius, shadowPaint)

            // White disc
            val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.FILL
            }
            canvas.drawCircle(center, center, radius, circlePaint)

            // Thin outline
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = green
                style = Paint.Style.STROKE
                strokeWidth = 1.2f * density
            }
            canvas.drawCircle(center, center, radius, borderPaint)

            // Count text
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = green
                textSize = (if (count < 100) 12f else 11f) * density
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val countStr = count.toString()
            val textBounds = Rect()
            textPaint.getTextBounds(countStr, 0, countStr.length, textBounds)
            val yOffset = center + textBounds.height() / 2f
            canvas.drawText(countStr, center, yOffset, textPaint)

            BitmapDrawable(context.resources, bitmap)
        }.also { clusterCountCache.put(count, it) }
    }

    private fun getCachedBitmapDrawable(
        context: Context,
        @DrawableRes resId: Int,
        dpWidth: Int,
        dpHeight: Int
    ): Drawable {
        return iconCache.getOrPut(resId) {
            createBitmapDrawableFromRes(context, resId, dpWidth, dpHeight)
        }
    }

    private fun createBitmapDrawableFromRes(
        context: Context,
        @DrawableRes resId: Int,
        dpWidth: Int,
        dpHeight: Int
    ): Drawable {
        val density = context.resources.displayMetrics.density
        val widthPx = (dpWidth * density).toInt().coerceAtLeast(32)
        val heightPx = (dpHeight * density).toInt().coerceAtLeast(32)

        val drawable = ContextCompat.getDrawable(context, resId)
            ?: return BitmapDrawable(context.resources, Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888))

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        return BitmapDrawable(context.resources, bitmap)
    }
}
