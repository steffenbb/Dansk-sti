package com.example.ui.viewmodel

import com.example.data.model.TrailEntity
import java.text.Collator
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** How "Alle ruter" in Udforsk is ordered (UX batch 3). */
enum class TrailSort { STANDARD, NEAREST, SHORTEST, LONGEST, MOST_SHELTERS, NAME }

/** The point "Nærmest" measures from: a searched place ([name] set) or the user's location. */
data class SortReference(val lat: Double, val lng: Double, val name: String? = null)

object TrailSorting {

    /**
     * Distance in km from a point to the nearest edge of the trail's bounding box (0 inside it),
     * or null if the trail has no box yet.
     */
    fun distanceToTrailKm(trail: TrailEntity, lat: Double, lng: Double): Double? {
        val s = trail.bboxSouth ?: return null
        val n = trail.bboxNorth ?: return null
        val w = trail.bboxWest ?: return null
        val e = trail.bboxEast ?: return null
        val clampedLat = lat.coerceIn(minOf(s, n), maxOf(s, n))
        val clampedLng = lng.coerceIn(minOf(w, e), maxOf(w, e))
        return haversineKm(lat, lng, clampedLat, clampedLng)
    }

    private fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        return 2 * 6371.0 * asin(sqrt(a))
    }

    /**
     * Orders [trails]. Unknown values (no length, no box) always go last so they never crowd out
     * real results; ties keep the catalogue order. NEAREST without a [reference] keeps the order.
     */
    fun sort(
        trails: List<TrailEntity>,
        sort: TrailSort,
        reference: SortReference?,
        kmOf: (TrailEntity) -> Double,
        sheltersOf: (TrailEntity) -> Int,
        locale: Locale = Locale("da", "DK")
    ): List<TrailEntity> = when (sort) {
        TrailSort.STANDARD -> trails
        TrailSort.NEAREST -> if (reference == null) trails else {
            trails.sortedBy { distanceToTrailKm(it, reference.lat, reference.lng) ?: Double.MAX_VALUE }
        }
        TrailSort.SHORTEST -> trails.sortedBy { kmOf(it).takeIf { km -> km > 0.0 } ?: Double.MAX_VALUE }
        TrailSort.LONGEST -> trails.sortedByDescending { kmOf(it).takeIf { km -> km > 0.0 } ?: -1.0 }
        TrailSort.MOST_SHELTERS -> trails.sortedByDescending { sheltersOf(it) }
        TrailSort.NAME -> {
            // Danish alphabetical order (Æ, Ø, Å last)
            val collator = Collator.getInstance(locale)
            trails.sortedWith { a, b -> collator.compare(a.name, b.name) }
        }
    }
}
