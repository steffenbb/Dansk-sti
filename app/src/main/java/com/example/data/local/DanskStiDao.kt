package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CachedRouteLegEntity
import com.example.data.model.CustomRouteEntity
import com.example.data.model.FriTeltningEntity
import com.example.data.model.PoiEntity
import com.example.data.model.ShelterEntity
import com.example.data.model.TrailEntity
import com.example.data.model.TripPlanEntity
import com.example.data.model.TripProgressEntity
import com.example.data.model.UserHazardNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DanskStiDao {

    // Trails
    @Query("SELECT * FROM trails ORDER BY computedWalkingKm DESC")
    fun getAllTrails(): Flow<List<TrailEntity>>

    @Query("SELECT * FROM trails")
    suspend fun getAllTrailsList(): List<TrailEntity>

    @Query("SELECT * FROM trails WHERE id = :id")
    suspend fun getTrailById(id: String): TrailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrails(trails: List<TrailEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrail(trail: TrailEntity)

    @Query("SELECT COUNT(*) FROM trails")
    suspend fun getTrailCount(): Int

    // Shelters
    @Query("SELECT * FROM shelters")
    fun getAllShelters(): Flow<List<ShelterEntity>>

    @Query("SELECT * FROM shelters")
    suspend fun getAllSheltersList(): List<ShelterEntity>

    @Query("SELECT * FROM shelters WHERE trailCorridorId = :trailId OR trailCorridorId IS NULL")
    suspend fun getSheltersForCorridor(trailId: String): List<ShelterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShelters(shelters: List<ShelterEntity>)

    @Query("SELECT COUNT(*) FROM shelters")
    suspend fun getShelterCount(): Int

    // Fri Teltning
    @Query("SELECT * FROM fri_teltning")
    fun getAllFriTeltning(): Flow<List<FriTeltningEntity>>

    @Query("SELECT * FROM fri_teltning")
    suspend fun getAllFriTeltningList(): List<FriTeltningEntity>

    @Query("SELECT * FROM fri_teltning WHERE trailCorridorId = :trailId OR trailCorridorId IS NULL")
    suspend fun getFriTeltningForCorridor(trailId: String): List<FriTeltningEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriTeltning(items: List<FriTeltningEntity>)

    @Query("SELECT COUNT(*) FROM fri_teltning")
    suspend fun getFriTeltningCount(): Int

    // POIs (Toilets, Water)
    @Query("SELECT * FROM pois")
    fun getAllPois(): Flow<List<PoiEntity>>

    @Query("SELECT * FROM pois")
    suspend fun getAllPoisList(): List<PoiEntity>

    @Query("SELECT * FROM pois WHERE type = :type")
    suspend fun getPoisByType(type: String): List<PoiEntity>

    @Query("SELECT COUNT(*) FROM pois")
    suspend fun getPoiCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPois(pois: List<PoiEntity>)

    // Trip Plans
    @Query("SELECT * FROM trip_plans ORDER BY createdAt DESC")
    fun getAllTripPlans(): Flow<List<TripPlanEntity>>

    @Query("SELECT * FROM trip_plans ORDER BY createdAt DESC")
    suspend fun getAllTripPlansList(): List<TripPlanEntity>

    @Query("SELECT * FROM trip_plans WHERE id = :id")
    suspend fun getTripPlanById(id: Long): TripPlanEntity?

    @Query("SELECT * FROM trip_plans ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestTripPlan(): TripPlanEntity?

    @Query("SELECT * FROM trip_plans WHERE trailId = :trailId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestTripPlanForTrail(trailId: String): TripPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripPlan(plan: TripPlanEntity): Long

    @Query("DELETE FROM trip_plans WHERE id = :id")
    suspend fun deleteTripPlan(id: Long)

    // Trip Stages (Phase 5)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripStages(stages: List<com.example.data.model.TripStageEntity>)

    @Query("SELECT * FROM trip_stages WHERE planId = :planId ORDER BY dayNumber ASC")
    fun getTripStagesForPlan(planId: Long): Flow<List<com.example.data.model.TripStageEntity>>

    @Query("SELECT * FROM trip_stages WHERE planId = :planId ORDER BY dayNumber ASC")
    suspend fun getTripStagesForPlanSync(planId: Long): List<com.example.data.model.TripStageEntity>

    @Query("DELETE FROM trip_stages WHERE planId = :planId")
    suspend fun deleteTripStages(planId: Long)

    // Trip Progress
    @Query("SELECT * FROM trip_progress WHERE planId = :planId")
    fun getTripProgress(planId: Long): Flow<TripProgressEntity?>

    @Query("SELECT * FROM trip_progress WHERE planId = :planId")
    suspend fun getTripProgressSync(planId: Long): TripProgressEntity?

    @Query("SELECT * FROM trip_progress WHERE planId = :planId")
    suspend fun getTripProgressListForPlanSync(planId: Long): List<TripProgressEntity>

    @Query("SELECT * FROM trip_progress WHERE isCompleted = 1")
    fun getCompletedTripProgressFlow(): Flow<List<TripProgressEntity>>

    /** The most recently active trip that isn't finished (Mine ture's "Fortsæt" card). */
    @Query("SELECT * FROM trip_progress WHERE isCompleted = 0 ORDER BY lastActiveTimestamp DESC LIMIT 1")
    fun getLatestUnfinishedTripProgressFlow(): Flow<TripProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTripProgress(progress: TripProgressEntity)

    @Update
    suspend fun updateTripProgress(progress: TripProgressEntity)

    @Query("DELETE FROM trip_progress WHERE planId = :planId")
    suspend fun deleteTripProgress(planId: Long)

    // User Hazard Notes (Mine noter)
    @Query("SELECT * FROM user_hazard_notes WHERE trailId = :trailId ORDER BY createdAt DESC")
    fun getHazardNotesForTrail(trailId: String): Flow<List<UserHazardNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHazardNote(note: UserHazardNoteEntity)

    @Query("DELETE FROM user_hazard_notes WHERE id = :id")
    suspend fun deleteHazardNote(id: String)

    // Trail POIs Join Table (Phase 2)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrailPois(items: List<com.example.data.model.TrailPoiEntity>)

    @Query("""
        SELECT s.* FROM shelters s
        INNER JOIN trail_pois tp ON s.id = tp.poiId
        WHERE (tp.trailId = :trailId OR tp.routeId = :trailId) AND tp.detourMeters <= 3000
        ORDER BY tp.kmOnRoute ASC
    """)
    suspend fun getSheltersForTrail(trailId: String): List<ShelterEntity>

    @Query("""
        SELECT trailKey, COUNT(*) AS shelterCount FROM (
          SELECT tp.trailId AS trailKey FROM trail_pois tp INNER JOIN shelters s ON s.id = tp.poiId
            WHERE tp.trailId IS NOT NULL AND tp.detourMeters <= 3000
          UNION ALL
          SELECT tp.routeId AS trailKey FROM trail_pois tp INNER JOIN shelters s ON s.id = tp.poiId
            WHERE tp.routeId IS NOT NULL AND (tp.trailId IS NULL OR tp.routeId != tp.trailId) AND tp.detourMeters <= 3000
        ) GROUP BY trailKey
    """)
    suspend fun getAttachedShelterCountsByTrail(): List<com.example.data.model.TrailShelterCountTuple>

    @Query("""
        SELECT p.* FROM pois p
        INNER JOIN trail_pois tp ON p.id = tp.poiId
        WHERE (tp.trailId = :trailId OR tp.routeId = :trailId) AND tp.detourMeters <= 3000
        ORDER BY tp.kmOnRoute ASC
    """)
    suspend fun getPoisForTrail(trailId: String): List<PoiEntity>

    @Query("""
        SELECT s.* FROM shelters s
        INNER JOIN trail_pois tp ON s.id = tp.poiId
        WHERE (tp.routeId = :routeId OR tp.trailId = :routeId) AND tp.detourMeters <= :maxDetour
        ORDER BY tp.kmOnRoute ASC
    """)
    suspend fun getSheltersForRoute(routeId: String, maxDetour: Double = 3000.0): List<ShelterEntity>

    @Query("""
        SELECT p.* FROM pois p
        INNER JOIN trail_pois tp ON p.id = tp.poiId
        WHERE (tp.routeId = :routeId OR tp.trailId = :routeId) AND tp.detourMeters <= :maxDetour
        ORDER BY tp.kmOnRoute ASC
    """)
    suspend fun getPoisForRoute(routeId: String, maxDetour: Double = 3000.0): List<PoiEntity>

    @Query("""
        SELECT s.* FROM shelters s
        INNER JOIN trail_pois tp ON s.id = tp.poiId
        WHERE (tp.trailId = :trailId OR tp.routeId = :trailId OR tp.routeId = :cleanRouteId OR tp.trailId = :prefixedRouteId) AND tp.detourMeters <= 3000
        ORDER BY tp.kmOnRoute ASC
    """)
    fun observeSheltersForTrailOrRoute(
        trailId: String,
        cleanRouteId: String = trailId.removePrefix("route_"),
        prefixedRouteId: String = "route_${trailId.removePrefix("route_")}"
    ): Flow<List<ShelterEntity>>

    @Query("""
        SELECT p.* FROM pois p
        INNER JOIN trail_pois tp ON p.id = tp.poiId
        WHERE (tp.trailId = :trailId OR tp.routeId = :trailId OR tp.routeId = :cleanRouteId OR tp.trailId = :prefixedRouteId) AND tp.detourMeters <= 3000
        ORDER BY tp.kmOnRoute ASC
    """)
    fun observePoisForTrailOrRoute(
        trailId: String,
        cleanRouteId: String = trailId.removePrefix("route_"),
        prefixedRouteId: String = "route_${trailId.removePrefix("route_")}"
    ): Flow<List<PoiEntity>>

    @Query("DELETE FROM trail_pois WHERE routeId = :routeId OR trailId = :routeId")
    suspend fun deletePoisForRoute(routeId: String)

    // Downloaded Offline Trails (Phase 4)
    @Query("SELECT * FROM downloaded_trails ORDER BY downloadedAt DESC")
    fun getAllDownloadedTrails(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.DownloadedTrailEntity>>

    @Query("SELECT * FROM downloaded_trails ORDER BY downloadedAt DESC")
    suspend fun getAllDownloadedTrailsList(): List<com.example.data.model.DownloadedTrailEntity>

    @Query("SELECT * FROM downloaded_trails WHERE trailId = :trailId LIMIT 1")
    suspend fun getDownloadedTrail(trailId: String): com.example.data.model.DownloadedTrailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedTrail(trail: com.example.data.model.DownloadedTrailEntity)

    @Query("DELETE FROM downloaded_trails WHERE trailId = :trailId")
    suspend fun deleteDownloadedTrail(trailId: String)

    // Saved Trails (Phase 6)
    @Query("SELECT * FROM saved_trails ORDER BY savedAt DESC")
    fun getAllSavedTrails(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.SavedTrailEntity>>

    @Query("SELECT * FROM saved_trails")
    suspend fun getAllSavedTrailsList(): List<com.example.data.model.SavedTrailEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_trails WHERE trailId = :trailId)")
    fun isTrailSaved(trailId: String): kotlinx.coroutines.flow.Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedTrail(saved: com.example.data.model.SavedTrailEntity)

    @Query("DELETE FROM saved_trails WHERE trailId = :trailId")
    suspend fun deleteSavedTrail(trailId: String)

    // Trip Gear Checklist Items (Phase 6)
    @Query("SELECT * FROM trip_gear_items WHERE planId = :planId ORDER BY category ASC, title ASC")
    fun getGearItemsForPlan(planId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.model.TripGearItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGearItems(items: List<com.example.data.model.TripGearItemEntity>)

    @androidx.room.Update
    suspend fun updateGearItem(item: com.example.data.model.TripGearItemEntity)

    @Query("DELETE FROM trip_gear_items WHERE id = :id")
    suspend fun deleteGearItem(id: String)

    // Recorded GPS Track Points & Day Stats (Phase 7a)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecordedTrackPoint(point: com.example.data.model.RecordedTrackPointEntity): Long

    @Query("SELECT * FROM recorded_track_points WHERE planId = :planId AND dayNumber = :dayNumber ORDER BY timestamp ASC")
    fun getRecordedTrackPointsForDay(planId: Long, dayNumber: Int): kotlinx.coroutines.flow.Flow<List<com.example.data.model.RecordedTrackPointEntity>>

    @Query("SELECT * FROM recorded_track_points WHERE planId = :planId AND dayNumber = :dayNumber ORDER BY timestamp ASC")
    suspend fun getRecordedTrackPointsForDaySync(planId: Long, dayNumber: Int): List<com.example.data.model.RecordedTrackPointEntity>

    @Query("SELECT * FROM recorded_track_points WHERE planId = :planId ORDER BY timestamp ASC")
    suspend fun getAllRecordedTrackPointsForPlanSync(planId: Long): List<com.example.data.model.RecordedTrackPointEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRecordedDayStat(stat: com.example.data.model.RecordedDayStatEntity)

    @Query("SELECT * FROM recorded_day_stats WHERE planId = :planId AND dayNumber = :dayNumber LIMIT 1")
    fun getRecordedDayStat(planId: Long, dayNumber: Int): kotlinx.coroutines.flow.Flow<com.example.data.model.RecordedDayStatEntity?>

    @Query("SELECT * FROM recorded_day_stats WHERE planId = :planId AND dayNumber = :dayNumber LIMIT 1")
    suspend fun getRecordedDayStatSync(planId: Long, dayNumber: Int): com.example.data.model.RecordedDayStatEntity?

    @Query("SELECT * FROM recorded_day_stats WHERE planId = :planId ORDER BY dayNumber ASC")
    fun getAllRecordedDayStats(planId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.model.RecordedDayStatEntity>>

    @Query("SELECT * FROM recorded_day_stats WHERE planId = :planId ORDER BY dayNumber ASC")
    suspend fun getAllRecordedDayStatsSync(planId: Long): List<com.example.data.model.RecordedDayStatEntity>

    @Query("DELETE FROM recorded_track_points WHERE planId = :planId")
    suspend fun deleteRecordedTrackPoints(planId: Long)

    @Query("DELETE FROM recorded_track_points WHERE planId = :planId AND dayNumber = :dayNumber")
    suspend fun deleteRecordedTrackPointsForDay(planId: Long, dayNumber: Int)

    @Query("DELETE FROM recorded_day_stats WHERE planId = :planId")
    suspend fun deleteRecordedDayStats(planId: Long)

    // Routing Cache (Phase 8)
    @Query("SELECT * FROM cached_route_legs WHERE cacheKey = :key LIMIT 1")
    suspend fun getCachedRouteLeg(key: String): com.example.data.model.CachedRouteLegEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedRouteLeg(entity: com.example.data.model.CachedRouteLegEntity)

    @Query("DELETE FROM cached_route_legs WHERE expiresAt < :currentTime")
    suspend fun deleteExpiredRouteLegs(currentTime: Long)

    // Custom Routes (Phase 9 - Rutebygger)
    @Query("SELECT * FROM custom_routes ORDER BY updatedAt DESC")
    fun getAllCustomRoutes(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.CustomRouteEntity>>

    @Query("SELECT * FROM custom_routes ORDER BY updatedAt DESC")
    suspend fun getAllCustomRoutesList(): List<com.example.data.model.CustomRouteEntity>

    @Query("SELECT * FROM custom_routes WHERE id = :id LIMIT 1")
    suspend fun getCustomRouteById(id: Long): com.example.data.model.CustomRouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomRoute(route: com.example.data.model.CustomRouteEntity): Long

    @Update
    suspend fun updateCustomRoute(route: com.example.data.model.CustomRouteEntity)

    @Delete
    suspend fun deleteCustomRoute(route: com.example.data.model.CustomRouteEntity)

    @Query("DELETE FROM custom_routes WHERE id = :id")
    suspend fun deleteCustomRouteById(id: Long)

    // Access Polygons (Phase 10)
    @Query("SELECT * FROM access_polygons WHERE minLat <= :maxLat AND maxLat >= :minLat AND minLng <= :maxLng AND maxLng >= :minLng")
    suspend fun getAccessPolygonsInBoundingBox(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<com.example.data.model.AccessPolygonEntity>

    @Query("SELECT * FROM access_polygons WHERE tileId = :tileId")
    suspend fun getAccessPolygonsByTileId(tileId: String): List<com.example.data.model.AccessPolygonEntity>

    @Query("DELETE FROM access_polygons WHERE tileId = :tileId")
    suspend fun deleteAccessPolygonsByTileId(tileId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccessPolygons(polygons: List<com.example.data.model.AccessPolygonEntity>)

    @Query("SELECT * FROM fri_teltning")
    suspend fun getAllFriTeltningDirect(): List<com.example.data.model.FriTeltningEntity>

    // User Custom Waypoints (Phase 12 Feature 6: Mine punkter)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWaypoint(waypoint: com.example.data.model.UserCustomWaypointEntity)

    @Query("SELECT * FROM user_custom_waypoints WHERE routeId = :routeId ORDER BY createdAt ASC")
    fun observeCustomWaypointsForRoute(routeId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.model.UserCustomWaypointEntity>>

    @Query("SELECT * FROM user_custom_waypoints WHERE routeId = :routeId ORDER BY createdAt ASC")
    suspend fun getCustomWaypointsForRoute(routeId: Long): List<com.example.data.model.UserCustomWaypointEntity>

    @Query("SELECT * FROM user_custom_waypoints ORDER BY createdAt ASC")
    fun getAllCustomWaypoints(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.UserCustomWaypointEntity>>

    @Query("SELECT * FROM user_custom_waypoints ORDER BY createdAt ASC")
    suspend fun getAllCustomWaypointsList(): List<com.example.data.model.UserCustomWaypointEntity>

    @Query("SELECT * FROM user_custom_waypoints WHERE id = :id LIMIT 1")
    suspend fun getCustomWaypointById(id: String): com.example.data.model.UserCustomWaypointEntity?

    @Query("DELETE FROM user_custom_waypoints WHERE id = :id")
    suspend fun deleteCustomWaypointById(id: String)

    // Marked Routes (Phase 13: Afmærkede ruter)
    @Query("SELECT * FROM marked_routes WHERE minLat <= :maxLat AND maxLat >= :minLat AND minLng <= :maxLng AND maxLng >= :minLng")
    suspend fun getMarkedRoutesInBbox(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<com.example.data.model.MarkedRouteEntity>

    @Query("""
        SELECT osmRelationId, name, lengthKm, operator, routeType, network, symbol, colorHex,
               minLat, maxLat, minLng, maxLng, cachedAt, LENGTH(segmentsJson) AS segmentsByteLength
        FROM marked_routes
        WHERE minLat <= :maxLat AND maxLat >= :minLat AND minLng <= :maxLng AND maxLng >= :minLng
    """)
    suspend fun getMarkedRouteHeadersInBbox(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ): List<com.example.data.model.MarkedRouteHeaderTuple>

    @Query("""
        SELECT osmRelationId, segmentsJson, cachedAt
        FROM marked_routes
        WHERE osmRelationId IN (:ids)
    """)
    suspend fun getMarkedRouteSegmentsByIds(
        ids: List<Long>
    ): List<com.example.data.model.MarkedRouteSegmentsTuple>

    @Query("""
        DELETE FROM marked_route_cache_boxes
        WHERE EXISTS (
            SELECT 1 FROM marked_routes r
            WHERE LENGTH(r.segmentsJson) > :maxBytes
              AND marked_route_cache_boxes.minLat <= r.maxLat
              AND marked_route_cache_boxes.maxLat >= r.minLat
              AND marked_route_cache_boxes.minLng <= r.maxLng
              AND marked_route_cache_boxes.maxLng >= r.minLng
        )
    """)
    suspend fun deleteCacheBoxesForOversizedMarkedRoutes(maxBytes: Int = 1_500_000): Int

    @Query("DELETE FROM marked_routes WHERE LENGTH(segmentsJson) > :maxBytes")
    suspend fun deleteOversizedMarkedRoutes(maxBytes: Int = 1_500_000): Int

    @Query("SELECT * FROM marked_routes WHERE osmRelationId = :relationId LIMIT 1")
    suspend fun getMarkedRouteById(relationId: Long): com.example.data.model.MarkedRouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarkedRoutes(routes: List<com.example.data.model.MarkedRouteEntity>)

    @Query("SELECT * FROM marked_route_cache_boxes WHERE minLat <= :maxLat AND maxLat >= :minLat AND minLng <= :maxLng AND maxLng >= :minLng")
    suspend fun getMarkedRouteCacheBoxes(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<com.example.data.model.MarkedRouteCacheBoxEntity>

    @Query("SELECT * FROM marked_route_cache_boxes WHERE boxKey IN (:keys)")
    suspend fun getMarkedRouteCacheBoxesByKeys(keys: List<String>): List<com.example.data.model.MarkedRouteCacheBoxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarkedRouteCacheBox(box: com.example.data.model.MarkedRouteCacheBoxEntity)

    @Query("DELETE FROM marked_routes WHERE cachedAt < :expiredTimestamp")
    suspend fun deleteExpiredMarkedRoutes(expiredTimestamp: Long)

    @Query("DELETE FROM marked_route_cache_boxes WHERE fetchedAt < :expiredTimestamp")
    suspend fun deleteExpiredMarkedRouteCacheBoxes(expiredTimestamp: Long)

    // Water Features (Vand overlay per 0.05x0.05 tile, 30 days cache)
    @Query("SELECT * FROM water_features WHERE minLat <= :maxLat AND maxLat >= :minLat AND minLng <= :maxLng AND maxLng >= :minLng")
    suspend fun getWaterFeaturesInBbox(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<com.example.data.model.WaterFeatureEntity>

    @Query("SELECT * FROM water_features WHERE tileId = :tileId")
    suspend fun getWaterFeaturesByTileId(tileId: String): List<com.example.data.model.WaterFeatureEntity>

    @Query("DELETE FROM water_features WHERE tileId = :tileId")
    suspend fun deleteWaterFeaturesByTileId(tileId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterFeatures(features: List<com.example.data.model.WaterFeatureEntity>)

    @Query("SELECT * FROM water_tile_cache WHERE tileId = :tileId LIMIT 1")
    suspend fun getWaterTileCache(tileId: String): com.example.data.model.WaterTileCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterTileCache(tile: com.example.data.model.WaterTileCacheEntity)

    @Query("DELETE FROM water_features WHERE fetchedAt < :expiredTimestamp")
    suspend fun deleteExpiredWaterFeatures(expiredTimestamp: Long)

    @Query("DELETE FROM water_tile_cache WHERE fetchedAt < :expiredTimestamp")
    suspend fun deleteExpiredWaterTileCache(expiredTimestamp: Long)

    @Query("SELECT * FROM recorded_day_stats ORDER BY lastTimestamp DESC")
    fun getAllRecordedDayStats(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.RecordedDayStatEntity>>

    @Query("DELETE FROM recorded_day_stats WHERE planId = :planId AND dayNumber = :dayNumber")
    suspend fun deleteRecordedDayStat(planId: Long, dayNumber: Int)

    suspend fun insertOrUpdateRecordedDayStat(stat: com.example.data.model.RecordedDayStatEntity) = saveRecordedDayStat(stat)

    suspend fun insertUserCustomWaypoint(waypoint: com.example.data.model.UserCustomWaypointEntity) = insertCustomWaypoint(waypoint)

    // Planner Drafts in Room (keyed per context)
    @Query("SELECT * FROM planner_drafts WHERE id = :id LIMIT 1")
    suspend fun getPlannerDraftByKey(id: String): com.example.data.model.PlannerDraftEntity?

    @Query("SELECT * FROM planner_drafts ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getPlannerDraft(): com.example.data.model.PlannerDraftEntity?

    @Query("SELECT * FROM planner_drafts")
    suspend fun getAllPlannerDrafts(): List<com.example.data.model.PlannerDraftEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlannerDraft(draft: com.example.data.model.PlannerDraftEntity)

    @Query("DELETE FROM planner_drafts WHERE id = :id")
    suspend fun deletePlannerDraftByKey(id: String)

    @Query("DELETE FROM planner_drafts")
    suspend fun clearPlannerDraft()

    // Offline Downloads in Progress
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineDownloadInProgress(record: com.example.data.model.OfflineDownloadInProgressEntity)

    @Query("SELECT * FROM offline_downloads_in_progress WHERE trailId = :trailId LIMIT 1")
    suspend fun getOfflineDownloadInProgress(trailId: String): com.example.data.model.OfflineDownloadInProgressEntity?

    @Query("SELECT * FROM offline_downloads_in_progress")
    suspend fun getAllOfflineDownloadsInProgressList(): List<com.example.data.model.OfflineDownloadInProgressEntity>

    @Query("DELETE FROM offline_downloads_in_progress WHERE trailId = :trailId")
    suspend fun deleteOfflineDownloadInProgress(trailId: String)

    @Query("DELETE FROM offline_downloads_in_progress")
    suspend fun clearAllOfflineDownloadsInProgress()

    @Query("UPDATE trails SET isGeometryDownloaded = 0")
    suspend fun resetAllTrailsGeometryDownloaded()

    @Query("UPDATE trails SET isGeometryDownloaded = :downloaded WHERE id = :trailId")
    suspend fun setTrailGeometryDownloaded(trailId: String, downloaded: Boolean)

    @Query("SELECT COALESCE(SUM(LENGTH(coordinatesJson) + COALESCE(LENGTH(name), 0) + 64), 0) FROM water_features")
    suspend fun getWaterFeaturesApproxBytes(): Long

    @Query("SELECT COUNT(*) * 64 FROM water_tile_cache")
    suspend fun getWaterTileCacheApproxBytes(): Long

    @Query("SELECT COALESCE(SUM(LENGTH(coordinatesJson) + COALESCE(LENGTH(name), 0) + 64), 0) FROM access_polygons")
    suspend fun getAccessPolygonsApproxBytes(): Long

    @Query("DELETE FROM water_features")
    suspend fun clearAllWaterFeatures()

    @Query("DELETE FROM water_tile_cache")
    suspend fun clearAllWaterTileCache()

    @Query("DELETE FROM access_polygons")
    suspend fun clearAllAccessPolygons()

    @Query("SELECT COALESCE(SUM(LENGTH(segmentsJson) + LENGTH(name) + 64), 0) FROM marked_routes")
    suspend fun getMarkedRoutesApproxBytes(): Long

    @Query("SELECT COUNT(*) * 64 FROM marked_route_cache_boxes")
    suspend fun getMarkedRouteBoxesApproxBytes(): Long

    @Query("DELETE FROM marked_routes")
    suspend fun clearAllMarkedRoutes()

    @Query("DELETE FROM marked_route_cache_boxes")
    suspend fun clearAllMarkedRouteCacheBoxes()

    @Query("SELECT COALESCE(SUM(LENGTH(pointsJson) + LENGTH(wayInfoJson) + 64), 0) FROM cached_route_legs")
    suspend fun getCachedRouteLegsApproxBytes(): Long

    @Query("DELETE FROM cached_route_legs")
    suspend fun clearAllCachedRouteLegs()

    // Round 21: GeoFA booking backfill on existing installs
    @Query("UPDATE shelters SET bookingRequired = :bookingRequired, bookingUrl = :bookingUrl, infoUrl = :infoUrl WHERE id = :id AND source = 'geofa'")
    suspend fun updateGeoFaShelterBookingFields(
        id: String,
        bookingRequired: Boolean,
        bookingUrl: String?,
        infoUrl: String?
    ): Int

    // Phase A: GeoFA fields v29 backfill on existing installs
    @Query("""
        UPDATE shelters SET
            description = :description,
            fee = :fee,
            accessibility = :accessibility,
            hasOwnTap = :hasOwnTap,
            seasonal = :seasonal,
            seasonInfo = :seasonInfo,
            open24h = :open24h,
            accessNote = :accessNote
        WHERE id = :id AND source = 'geofa'
    """)
    suspend fun updateGeoFaShelterFieldsV29(
        id: String,
        description: String?,
        fee: Boolean?,
        accessibility: String?,
        hasOwnTap: Boolean?,
        seasonal: String?,
        seasonInfo: String?,
        open24h: Boolean?,
        accessNote: String?
    ): Int

    @Query("UPDATE fri_teltning SET rulesSummary = :rulesSummary WHERE id = :id AND source = 'geofa'")
    suspend fun updateGeoFaFriTeltningFieldsV29(
        id: String,
        rulesSummary: String?
    ): Int

    @Query("""
        UPDATE pois SET
            seasonal = :seasonal,
            subtype = :subtype,
            detailsJson = :detailsJson,
            fee = :fee
        WHERE id = :id AND source = 'geofa'
    """)
    suspend fun updateGeoFaPoiFieldsV29(
        id: String,
        seasonal: String?,
        subtype: String?,
        detailsJson: String?,
        fee: Boolean
    ): Int

    @Query("DELETE FROM shelters WHERE source = 'geofa' AND id IN (:ids)")
    suspend fun deleteGeoFaSheltersByIds(ids: List<String>): Int

    @Query("DELETE FROM fri_teltning WHERE source = 'geofa' AND id IN (:ids)")
    suspend fun deleteGeoFaFriTeltningByIds(ids: List<String>): Int

    @Query("DELETE FROM pois WHERE source = 'geofa' AND id IN (:ids)")
    suspend fun deleteGeoFaPoisByIds(ids: List<String>): Int

    @Query("UPDATE shelters SET hasWaterNearby = 1 WHERE hasOwnTap = 1")
    suspend fun markSheltersWithOwnTapAsWaterNearby(): Int

    // Round 21: Packing list helpers
    @Query("SELECT * FROM trip_gear_items ORDER BY category ASC, title ASC")
    fun getAllGearItems(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.TripGearItemEntity>>

    @Query("SELECT * FROM trip_gear_items WHERE planId = :planId ORDER BY category ASC, title ASC")
    suspend fun getGearItemsForPlanSync(planId: Long): List<com.example.data.model.TripGearItemEntity>

    @Query("DELETE FROM trip_gear_items WHERE planId = :planId")
    suspend fun deleteGearItemsForPlan(planId: Long)

    // Round 21: Trip Diary (trip_diary_entries)
    @Query("SELECT * FROM trip_diary_entries WHERE planId = :planId ORDER BY dayNumber ASC")
    fun getDiaryEntriesForPlan(planId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.model.TripDiaryEntryEntity>>

    fun observeTripDiaryEntriesForPlan(planId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.model.TripDiaryEntryEntity>> =
        getDiaryEntriesForPlan(planId)

    @Query("SELECT * FROM trip_diary_entries WHERE planId = :planId ORDER BY dayNumber ASC")
    suspend fun getDiaryEntriesForPlanSync(planId: Long): List<com.example.data.model.TripDiaryEntryEntity>

    suspend fun getTripDiaryEntriesForPlanSync(planId: Long): List<com.example.data.model.TripDiaryEntryEntity> =
        getDiaryEntriesForPlanSync(planId)

    @Query("SELECT * FROM trip_diary_entries")
    fun getAllDiaryEntries(): kotlinx.coroutines.flow.Flow<List<com.example.data.model.TripDiaryEntryEntity>>

    @Query("SELECT * FROM trip_diary_entries")
    suspend fun getAllTripDiaryEntriesList(): List<com.example.data.model.TripDiaryEntryEntity>

    @Query("SELECT * FROM trip_diary_entries WHERE planId = :planId AND dayNumber = :dayNumber LIMIT 1")
    fun getDiaryEntry(planId: Long, dayNumber: Int): kotlinx.coroutines.flow.Flow<com.example.data.model.TripDiaryEntryEntity?>

    @Query("SELECT * FROM trip_diary_entries WHERE planId = :planId AND dayNumber = :dayNumber LIMIT 1")
    suspend fun getDiaryEntrySync(planId: Long, dayNumber: Int): com.example.data.model.TripDiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiaryEntry(entry: com.example.data.model.TripDiaryEntryEntity)

    suspend fun insertOrUpdateTripDiaryEntry(entry: com.example.data.model.TripDiaryEntryEntity) =
        upsertDiaryEntry(entry)

    @Query("DELETE FROM trip_diary_entries WHERE planId = :planId")
    suspend fun deleteDiaryEntriesForPlan(planId: Long)

    // Round 21: Weather Cache (weather_cache)
    @Query("SELECT * FROM weather_cache WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getWeatherCache(cacheKey: String): com.example.data.model.WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache WHERE latRounded = :latRounded AND lngRounded = :lngRounded LIMIT 1")
    suspend fun getWeatherCacheByCoords(latRounded: Double, lngRounded: Double): com.example.data.model.WeatherCacheEntity?

    suspend fun getWeatherCache(latRounded: Double, lngRounded: Double): com.example.data.model.WeatherCacheEntity? =
        getWeatherCache(String.format(java.util.Locale.US, "%.2f_%.2f", latRounded, lngRounded))
            ?: getWeatherCacheByCoords(latRounded, lngRounded)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeatherCache(cache: com.example.data.model.WeatherCacheEntity)

    suspend fun insertWeatherCache(cache: com.example.data.model.WeatherCacheEntity) =
        upsertWeatherCache(cache)

    @Query("DELETE FROM weather_cache WHERE fetchedAt < :expiredBefore")
    suspend fun deleteExpiredWeatherCache(expiredBefore: Long)

    // Round 21: Statistics & Widget helpers
    @Query("SELECT * FROM recorded_day_stats ORDER BY lastTimestamp DESC")
    suspend fun getAllRecordedDayStatsList(): List<com.example.data.model.RecordedDayStatEntity>

    @Query("SELECT * FROM trip_progress")
    suspend fun getAllTripProgressList(): List<TripProgressEntity>

    @Query("SELECT * FROM trip_progress")
    fun getAllTripProgressSync(): List<TripProgressEntity>

    @Query("SELECT * FROM trip_plans WHERE id = :id LIMIT 1")
    fun getSavedPlanByIdSync(id: Long): TripPlanEntity?

    @Query("SELECT * FROM trip_stages WHERE planId = :planId ORDER BY dayNumber ASC")
    fun getStagesForPlanSync(planId: Long): List<com.example.data.model.TripStageEntity>

    @Query("SELECT * FROM marked_routes")
    suspend fun getAllMarkedRoutesList(): List<com.example.data.model.MarkedRouteEntity>
}



