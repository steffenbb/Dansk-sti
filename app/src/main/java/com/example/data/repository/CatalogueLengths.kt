package com.example.data.repository

import android.content.Context
import com.example.data.model.TrailEntity

/**
 * A trail's length for display (UX batch 1).
 *
 * [TrailEntity.computedWalkingKm] is measured from the downloaded route geometry and stays 0 until
 * then (RULES.md: no typed lengths). Before download, the bundled catalogue
 * (`assets/catalogue/catalogue_metadata.json`, generated from OpenStreetMap relations) already holds
 * the walking length the generator computed for each trail; it is shown as an estimate ("ca.") so a
 * new user can compare trails without downloading each one.
 */
data class TrailLength(val km: Double, val isEstimate: Boolean) {
    val isKnown: Boolean get() = km > 0.0
}

object CatalogueLengths {

    private const val ASSET_PATH = "catalogue/catalogue_metadata.json"

    @Volatile
    private var cache: Map<String, Double>? = null

    /** Estimated walking km per trail id from the bundled catalogue (empty if unreadable). */
    fun estimates(context: Context): Map<String, Double> {
        cache?.let { return it }
        val parsed = runCatching {
            context.applicationContext.assets.open(ASSET_PATH).bufferedReader().use { parse(it.readText()) }
        }.getOrDefault(emptyMap())
        cache = parsed
        return parsed
    }

    /** trails[].id → trails[].computedWalkingKm (> 0 only). */
    internal fun parse(json: String): Map<String, Double> {
        val root = runCatching { org.json.JSONObject(json) }.getOrNull() ?: return emptyMap()
        val arr = root.optJSONArray("trails") ?: return emptyMap()
        val out = HashMap<String, Double>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val id = item.optString("id", "").takeIf { it.isNotBlank() } ?: continue
            val km = item.optDouble("computedWalkingKm", Double.NaN)
            if (!km.isNaN() && km > 0.0) out[id] = km
        }
        return out
    }

    /** Measured length once downloaded, else the catalogue estimate, else unknown (0). */
    fun lengthFor(trail: TrailEntity, context: Context?): TrailLength {
        if (trail.isGeometryDownloaded && trail.computedWalkingKm > 0.0) {
            return TrailLength(trail.computedWalkingKm, isEstimate = false)
        }
        // Not downloaded: the catalogue estimate (the start-up catalogue step may also have copied it
        // into computedWalkingKm on a first launch; either way it's an estimate until the route exists)
        val est = context?.let { estimates(it)[trail.id] }?.takeIf { it > 0.0 }
            ?: trail.computedWalkingKm.takeIf { it > 0.0 }
            ?: 0.0
        return TrailLength(est, isEstimate = est > 0.0)
    }

    /** Same as [lengthFor] but just the number, for filters and sorting. */
    fun effectiveKm(trail: TrailEntity, context: Context?): Double = lengthFor(trail, context).km

    internal fun resetForTesting() { cache = null }
}
