package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DanskStiApp
import com.example.data.model.DiscoveredHikingRouteDto
import com.example.data.model.FriTeltningEntity
import com.example.data.model.GeoPointDto
import com.example.data.model.PoiEntity
import com.example.data.model.ShelterEntity
import com.example.data.model.TrailDownloadProgress
import com.example.data.model.TrailEntity
import com.example.data.remote.PlaceSearchResult
import com.example.data.repository.DanskStiRepository
import com.example.data.repository.TrailGeometryRepository
import com.example.util.GeoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class LengthFilter {
    ALL,
    SHORT,
    MEDIUM,
    LONG;

    val label: String
        get() = when (this) {
            ALL -> com.example.util.AppLocaleHelper.strOrNull(null, com.example.R.string.explore_length_all) ?: "Alle længder"
            SHORT -> "< 50 km"
            MEDIUM -> "50–150 km"
            LONG -> "> 150 km"
        }
}

enum class OvernightFilter {
    ALL,
    SHELTERS,
    FRI_TELTNING;

    val label: String
        get() = when (this) {
            ALL -> com.example.util.AppLocaleHelper.strOrNull(null, com.example.R.string.explore_overnight_all) ?: "Alle"
            SHELTERS -> com.example.util.AppLocaleHelper.strOrNull(null, com.example.R.string.explore_filter_shelters) ?: "Shelters undervejs"
            FRI_TELTNING -> com.example.util.AppLocaleHelper.strOrNull(null, com.example.R.string.explore_filter_fri_teltning) ?: "Fri teltning"
        }
}

data class TrailCardMetrics(
    val shelterCount: Int = 0,
    val friTeltningCount: Int = 0,
    val ascentMeters: Int? = null,
    val estimatedDays: Int = 1,
    val geometryPoints: List<GeoPointDto> = emptyList()
)

@OptIn(FlowPreview::class)
class ExploreViewModel(application: Application) : AndroidViewModel(application) {

    private val app: DanskStiApp
        get() = try { DanskStiApp.instance } catch (_: Exception) { getApplication() as DanskStiApp }
    private val repository: DanskStiRepository
        get() = app.repository
    val settingsRepository
        get() = com.example.DanskStiApp.getSettingsRepository(app)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedRegion = MutableStateFlow<String?>(null)
    val selectedRegion: StateFlow<String?> = _selectedRegion.asStateFlow()

    private val _lengthFilter = MutableStateFlow(LengthFilter.ALL)
    val lengthFilter: StateFlow<LengthFilter> = _lengthFilter.asStateFlow()

    private val _overnightFilter = MutableStateFlow(OvernightFilter.ALL)
    val overnightFilter: StateFlow<OvernightFilter> = _overnightFilter.asStateFlow()

    private val _flerdagesOnly = MutableStateFlow(false)
    val flerdagesOnly: StateFlow<Boolean> = _flerdagesOnly.asStateFlow()

    private val _sheltersUndervejs = MutableStateFlow(false)
    val sheltersUndervejs: StateFlow<Boolean> = _sheltersUndervejs.asStateFlow()

    private val _friTeltningOnly = MutableStateFlow(false)
    val friTeltningOnly: StateFlow<Boolean> = _friTeltningOnly.asStateFlow()

    // UX batch 3: sort order for "Alle ruter", and the searched place "Nærmest" measures from
    private val _trailSort = MutableStateFlow(TrailSort.STANDARD)
    val trailSort: StateFlow<TrailSort> = _trailSort.asStateFlow()

    private val _sortPlace = MutableStateFlow<SortReference?>(null)
    val sortPlace: StateFlow<SortReference?> = _sortPlace.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val downloadProgress: StateFlow<Map<String, TrailDownloadProgress>> =
        TrailGeometryRepository.globalDownloadProgress

    private val _rawMoreMarkedRoutes = MutableStateFlow<List<DiscoveredHikingRouteDto>>(emptyList())
    private val _isLoadingMoreMarkedRoutes = MutableStateFlow(false)
    val isLoadingMoreMarkedRoutes: StateFlow<Boolean> = _isLoadingMoreMarkedRoutes.asStateFlow()

    private val _downloadingDiscoveredRelationId = MutableStateFlow<Long?>(null)
    val downloadingDiscoveredRelationId: StateFlow<Long?> = _downloadingDiscoveredRelationId.asStateFlow()

    val allTrails: StateFlow<List<TrailEntity>> = repository.getAllTrails().map { list ->
        if (list.isEmpty()) com.example.data.local.PreseededData.getInitialTrails() else list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.local.PreseededData.getInitialTrails())

    val moreMarkedRoutes: StateFlow<List<DiscoveredHikingRouteDto>> = combine(
        _rawMoreMarkedRoutes,
        allTrails,
        _searchQuery
    ) { discovered, catalogue, query ->
        val catalogueIds = catalogue.mapNotNull { it.osmRelationId }.toSet()
        discovered
            .filter { it.osmRelationId !in catalogueIds }
            .filter { route ->
                query.isBlank() ||
                    route.name.contains(query, ignoreCase = true) ||
                    (route.ref?.contains(query, ignoreCase = true) == true)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedTrails: StateFlow<List<TrailEntity>> = repository.getSavedTrails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedTrailIds: StateFlow<Set<String>> = combine(savedTrails) { (saved) ->
        saved.map { it.id }.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allShelters: StateFlow<List<ShelterEntity>> = repository.getAllSheltersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFriTeltning: StateFlow<List<FriTeltningEntity>> = repository.getAllFriTeltningFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPois: StateFlow<List<PoiEntity>> = repository.getAllPoisFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _shelterCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val shelterCounts: StateFlow<Map<String, Int>> = _shelterCounts.asStateFlow()

    private val _friTeltningCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val friTeltningCounts: StateFlow<Map<String, Int>> = _friTeltningCounts.asStateFlow()

    private val _trailMetrics = MutableStateFlow<Map<String, TrailCardMetrics>>(emptyMap())
    val trailMetrics: StateFlow<Map<String, TrailCardMetrics>> = _trailMetrics.asStateFlow()

    private val _placeSuggestions = MutableStateFlow<List<PlaceSearchResult>>(emptyList())
    val placeSuggestions: StateFlow<List<PlaceSearchResult>> = _placeSuggestions.asStateFlow()

    private val _groupedSearchResults = MutableStateFlow(com.example.data.remote.GroupedSearchResults())
    val groupedSearchResults: StateFlow<com.example.data.remote.GroupedSearchResults> = _groupedSearchResults.asStateFlow()

    private val _selectedTrailForPeek = MutableStateFlow<TrailEntity?>(null)
    val selectedTrailForPeek: StateFlow<TrailEntity?> = _selectedTrailForPeek.asStateFlow()

    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation.asStateFlow()

    private val _searchedMapFocus = MutableStateFlow<Pair<Double, Double>?>(null)
    val searchedMapFocus: StateFlow<Pair<Double, Double>?> = _searchedMapFocus.asStateFlow()

    fun focusMapOnSearchedPlace(lat: Double, lng: Double) {
        if (lat.isFinite() && lng.isFinite() && (lat != 0.0 || lng != 0.0)) {
            _searchedMapFocus.value = Pair(lat, lng)
        }
    }

    private val _userLocationStaleMessage = MutableStateFlow<String?>(null)
    val userLocationStaleMessage: StateFlow<String?> = _userLocationStaleMessage.asStateFlow()

    var freshLocationTimeoutMs: Long = com.example.ui.map.LiveMapLocationState.CURRENT_LOCATION_TIMEOUT_MS
    var customLocationResolver: (suspend (timeoutMs: Long) -> com.example.ui.map.FreshLocationResolution)? = null

    fun updateUserLocation(
        lat: Double,
        lng: Double,
        fixTimeMs: Long? = null,
        staleMessage: String? = null
    ) {
        if (lat.isFinite() && lng.isFinite() && (lat != 0.0 || lng != 0.0)) {
            _userLocation.value = Pair(lat, lng)
            _userLocationStaleMessage.value = staleMessage ?: fixTimeMs?.let {
                com.example.ui.map.LiveMapLocationState.formatOldFixMessage(it)
            }
        } else {
            _userLocation.value = null
            _userLocationStaleMessage.value = null
        }
    }

    fun clearUserLocation() {
        _userLocation.value = null
        _userLocationStaleMessage.value = null
    }

    fun refreshUserLocationWithFreshness(
        openNearbySpotsSheet: Boolean = false,
        fallbackLocation: android.location.Location? = null,
        fallbackMapCenter: Pair<Double, Double>? = null
    ) {
        viewModelScope.launch {
            val resolver = customLocationResolver
            val res = if (resolver != null) {
                resolver.invoke(freshLocationTimeoutMs)
            } else {
                com.example.ui.map.LiveMapLocationState.resolveFreshOrFallbackLocation(
                    context = app,
                    timeoutMs = freshLocationTimeoutMs,
                    fallbackCandidate = fallbackLocation
                )
            }
            val loc = res.location
            if (loc != null) {
                updateUserLocation(
                    lat = loc.latitude,
                    lng = loc.longitude,
                    staleMessage = res.staleMessage
                )
                if (openNearbySpotsSheet) {
                    findNearbyOvernights(loc.latitude, loc.longitude, isMapCenter = false)
                }
            } else {
                clearUserLocation()
                if (openNearbySpotsSheet && fallbackMapCenter != null) {
                    val (cLat, cLng) = fallbackMapCenter
                    if (cLat != 0.0 || cLng != 0.0) {
                        findNearbyOvernights(cLat, cLng, isMapCenter = true)
                    }
                }
            }
        }
    }

    init {
        loadMetadataAndCounts()
        refreshMoreMarkedRoutes(forceRefresh = false)

        viewModelScope.launch {
            _searchQuery
                .debounce(400L)
                .collectLatest { query ->
                    if (query.trim().length >= 2) {
                        val grouped = repository.searchGroupedInDenmark(query)
                        _groupedSearchResults.value = grouped
                        _placeSuggestions.value = repository.searchPlacesInDenmark(query, grouped)
                    } else {
                        _groupedSearchResults.value = com.example.data.remote.GroupedSearchResults()
                        _placeSuggestions.value = emptyList()
                    }
                }
        }
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /** Pull-to-refresh in Udforsk (UX batch 5): fetch the marked routes again (the catalogue is local). */
    fun refreshFromPull() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val routes = withContext(Dispatchers.IO) { repository.getMoreMarkedHikingRoutes(forceRefresh = true) }
                _rawMoreMarkedRoutes.value = routes
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep the current list when offline
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun refreshMoreMarkedRoutes(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoadingMoreMarkedRoutes.value = true
            try {
                val routes = withContext(Dispatchers.IO) {
                    repository.getMoreMarkedHikingRoutes(forceRefresh = forceRefresh)
                }
                _rawMoreMarkedRoutes.value = routes
            } catch (_: Exception) {
                // Keep existing list if offline
            } finally {
                _isLoadingMoreMarkedRoutes.value = false
            }
        }
    }

    fun saveAndDownloadDiscoveredRoute(
        route: DiscoveredHikingRouteDto,
        onSaved: (TrailEntity?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _downloadingDiscoveredRelationId.value = route.osmRelationId
            try {
                val result = withContext(Dispatchers.IO) {
                    repository.saveAndDownloadDiscoveredRoute(route)
                }
                val savedTrail = result.getOrNull()
                onSaved(savedTrail)
            } finally {
                _downloadingDiscoveredRelationId.value = null
            }
        }
    }

    data class CachedGeometry(
        val points: List<GeoPointDto>,
        val walkingKm: Double,
        val ascentM: Int?
    )

    internal val cachedGeometryMetricsByKey: MutableMap<String, Pair<String, CachedGeometry>> =
        java.util.concurrent.ConcurrentHashMap()

    internal suspend fun getOrLoadCachedGeometryForTrail(t: TrailEntity): CachedGeometry? {
        val versionKey = "${t.isGeometryDownloaded}_${t.lastUpdated}_${t.computedWalkingKm}"
        val cachedEntry = cachedGeometryMetricsByKey[t.id]
        if (cachedEntry != null && cachedEntry.first == versionKey) {
            return cachedEntry.second
        }
        val geom = try {
            repository.getTrailGeometry(t.id)
        } catch (_: Exception) {
            null
        } ?: return null
        val cachedGeom = CachedGeometry(
            points = geom.segments.flatMap { it.points },
            walkingKm = geom.totalWalkingKm,
            ascentM = geom.totalAscentM
        )
        cachedGeometryMetricsByKey[t.id] = versionKey to cachedGeom
        return cachedGeom
    }

    fun loadMetadataAndCounts() {
        viewModelScope.launch {
            _errorMessage.value = null
            try {
                withContext(Dispatchers.IO) {
                    runCatching { repository.initializePreseededDataIfEmpty() }
                }
                combine(
                    allTrails,
                    settingsRepository.settingsFlow.map { it.dailyTargetKm }
                ) { trails, dailyTargetKm ->
                    trails to dailyTargetKm
                }.collect { (trails, dailyTargetKm) ->
                    if (trails.isNotEmpty()) {
                        _errorMessage.value = null
                        withContext(Dispatchers.IO) {
                            runCatching {
                                val sCounts = runCatching { repository.getShelterCountsForTrails(trails) }.getOrDefault(emptyMap())
                                val fCounts = mutableMapOf<String, Int>()
                                val metricsMap = mutableMapOf<String, TrailCardMetrics>()
                                val allFt = runCatching { repository.getAllFriTeltning() }.getOrDefault(emptyList())

                                for (t in trails) {
                                    val sCount = sCounts[t.id] ?: 0

                                    val computedReg = GeoUtils.computeDanishRegionForTrail(t)
                                    val fCount = if (t.bboxSouth != null && t.bboxNorth != null && t.bboxWest != null && t.bboxEast != null) {
                                        allFt.count { ft ->
                                            ft.centerLat in (t.bboxSouth - 0.04)..(t.bboxNorth + 0.04) &&
                                                ft.centerLng in (t.bboxWest - 0.06)..(t.bboxEast + 0.06)
                                        }
                                    } else {
                                        allFt.count { ft ->
                                            ft.trailCorridorId == t.id ||
                                                (computedReg.isNotEmpty() && ft.name.contains(computedReg, ignoreCase = true))
                                        }
                                    }
                                    fCounts[t.id] = fCount

                                    val cachedGeom = getOrLoadCachedGeometryForTrail(t)
                                    val pts = cachedGeom?.points ?: emptyList()
                                    val geomWalkingKm = cachedGeom?.walkingKm ?: 0.0
                                    val geomAscentM = cachedGeom?.ascentM?.takeIf { it > 0 }
                                    val computedKm = geomWalkingKm.takeIf { it > 0.0 } ?: t.computedWalkingKm
                                    val estDays = GeoUtils.estimateDays(computedKm, dailyTargetKm)

                                    metricsMap[t.id] = TrailCardMetrics(
                                        shelterCount = sCount,
                                        friTeltningCount = fCount,
                                        ascentMeters = geomAscentM,
                                        estimatedDays = estDays,
                                        geometryPoints = pts
                                    )
                                }
                                _shelterCounts.value = sCounts
                                _friTeltningCounts.value = fCounts
                                _trailMetrics.value = metricsMap
                            }
                        }
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (allTrails.value.isEmpty()) {
                    _errorMessage.value = com.example.util.AppLocaleHelper.str(getApplication(), com.example.R.string.explore_error_load_trails)
                }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private val unsortedFilteredTrails = combine(
        allTrails,
        _searchQuery,
        _selectedRegion,
        _lengthFilter,
        _overnightFilter,
        _flerdagesOnly,
        _sheltersUndervejs,
        _friTeltningOnly,
        _shelterCounts,
        _friTeltningCounts
    ) { args: Array<Any?> ->
        val trails = args[0] as List<TrailEntity>
        val query = args[1] as String
        val region = args[2] as String?
        val length = args[3] as LengthFilter
        val overnight = args[4] as OvernightFilter
        val flerdages = args[5] as Boolean
        val sheltersToggle = args[6] as Boolean
        val friTeltningToggle = args[7] as Boolean
        val sCounts = args[8] as Map<String, Int>
        val fCounts = args[9] as Map<String, Int>

        trails.filter { trail ->
            val computedRegion = GeoUtils.computeDanishRegionForTrail(trail)
            // Measured length, or the catalogue estimate before download (UX batch 1), so the length
            // filters work before anything is downloaded
            val computedKm = com.example.data.repository.CatalogueLengths.effectiveKm(trail, getApplication())

            val matchesQuery = query.isBlank() ||
                trail.name.contains(query, ignoreCase = true) ||
                computedRegion.contains(query, ignoreCase = true) ||
                trail.description.contains(query, ignoreCase = true)

            val matchesRegion = if (region == null) {
                true
            } else if (computedRegion.isEmpty()) {
                false
            } else {
                computedRegion.equals(region, ignoreCase = true) ||
                    (region.startsWith("Fyn", ignoreCase = true) && computedRegion.startsWith("Fyn", ignoreCase = true)) ||
                    (region.startsWith("Sjælland", ignoreCase = true) && computedRegion.startsWith("Sjælland", ignoreCase = true))
            }

            val hasUnknownLength = computedKm <= 0.0
            val matchesLength = hasUnknownLength || when (length) {
                LengthFilter.ALL -> true
                LengthFilter.SHORT -> computedKm < 50.0
                LengthFilter.MEDIUM -> computedKm in 50.0..150.0
                LengthFilter.LONG -> computedKm > 150.0
            }

            val matchesFlerdages = !flerdages || computedKm >= 25.0

            val hasShelters = (sCounts[trail.id] ?: 0) > 0
            val hasFriTeltning = (fCounts[trail.id] ?: 0) > 0

            val matchesOvernightEnum = when (overnight) {
                OvernightFilter.ALL -> true
                OvernightFilter.SHELTERS -> hasShelters
                OvernightFilter.FRI_TELTNING -> hasFriTeltning
            }

            val matchesSheltersChip = !sheltersToggle || hasShelters
            val matchesFriTeltningChip = !friTeltningToggle || hasFriTeltning

            matchesQuery && matchesRegion && matchesLength && matchesFlerdages &&
                matchesOvernightEnum && matchesSheltersChip && matchesFriTeltningChip
        }
    }

    /** The filtered trails in the chosen sort order (UX batch 3). */
    val filteredTrails: StateFlow<List<TrailEntity>> = combine(
        unsortedFilteredTrails,
        _trailSort,
        _sortPlace,
        _userLocation,
        _shelterCounts
    ) { trails, sort, place, location, sCounts ->
        val reference = place ?: location?.let { SortReference(it.first, it.second) }
        TrailSorting.sort(
            trails = trails,
            sort = sort,
            reference = reference,
            kmOf = { com.example.data.repository.CatalogueLengths.effectiveKm(it, getApplication()) },
            sheltersOf = { sCounts[it.id] ?: 0 }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.local.PreseededData.getInitialTrails())

    val nearbyTrails: StateFlow<List<TrailEntity>> = combine(
        filteredTrails,
        _userLocation
    ) { trails, loc ->
        if (loc == null) {
            emptyList()
        } else {
            val (uLat, uLng) = loc
            trails.mapNotNull { t ->
                val south = t.bboxSouth
                val north = t.bboxNorth
                val west = t.bboxWest
                val east = t.bboxEast
                val sLat = t.startLat
                val sLng = t.startLng
                if (south != null && north != null && west != null && east != null) {
                    val cLat = (south + north) / 2.0
                    val cLng = (west + east) / 2.0
                    Pair(t, GeoUtils.haversineMeters(uLat, uLng, cLat, cLng))
                } else if (sLat != null && sLng != null && (sLat != 0.0 || sLng != 0.0)) {
                    Pair(t, GeoUtils.haversineMeters(uLat, uLng, sLat, sLng))
                } else {
                    null
                }
            }.sortedBy { it.second }.map { it.first }.take(4)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _shortMarkedRoutesNearYou = MutableStateFlow<List<com.example.data.model.MarkedRouteDto>>(emptyList())
    val shortMarkedRoutesNearYou: StateFlow<List<com.example.data.model.MarkedRouteDto>> = _shortMarkedRoutesNearYou.asStateFlow()

    val shortTrailsNearYou: StateFlow<List<TrailEntity>> = combine(
        allTrails,
        _userLocation
    ) { trails, loc ->
        if (loc == null) {
            emptyList()
        } else {
            filterShortTrailsNearYou(trails, loc.first, loc.second)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _userLocation.collectLatest { loc ->
                if (loc == null) {
                    _shortMarkedRoutesNearYou.value = emptyList()
                } else {
                    val shortRoutes = withContext(Dispatchers.IO) {
                        runCatching {
                            repository.getShortMarkedRoutesNearLocation(loc.first, loc.second)
                        }.getOrDefault(emptyList())
                    }
                    _shortMarkedRoutesNearYou.value = shortRoutes
                }
            }
        }
    }

    companion object {
        fun filterShortMarkedRoutesNearYou(
            routes: List<com.example.data.model.MarkedRouteDto>,
            userLat: Double,
            userLng: Double,
            minKm: Double = 3.0,
            maxKm: Double = 20.0,
            maxRadiusMeters: Double = 15_000.0
        ): List<com.example.data.model.MarkedRouteDto> =
            com.example.data.repository.MarkedRouteRepository.filterShortMarkedRoutesNearYou(
                routes = routes,
                userLat = userLat,
                userLng = userLng,
                minKm = minKm,
                maxKm = maxKm,
                maxRadiusMeters = maxRadiusMeters
            )

        /**
         * Part F4: Returns trails of 3–20 km within 15 km of the user's position ([userLat], [userLng]),
         * sorted by distance from the user.
         */
        fun filterShortTrailsNearYou(
            trails: List<TrailEntity>,
            userLat: Double,
            userLng: Double,
            minKm: Double = 3.0,
            maxKm: Double = 20.0,
            maxRadiusMeters: Double = 15_000.0
        ): List<TrailEntity> {
            return trails.mapNotNull { t ->
                val km = t.computedWalkingKm
                if (km < minKm || km > maxKm) return@mapNotNull null

                val sLat = t.startLat
                val sLng = t.startLng
                val eLat = t.endLat
                val eLng = t.endLng

                val distM = when {
                    sLat != null && sLng != null && (sLat != 0.0 || sLng != 0.0) -> {
                        val startDist = GeoUtils.haversineMeters(userLat, userLng, sLat, sLng)
                        val endDist = if (eLat != null && eLng != null && (eLat != 0.0 || eLng != 0.0)) {
                            GeoUtils.haversineMeters(userLat, userLng, eLat, eLng)
                        } else Double.MAX_VALUE
                        minOf(startDist, endDist)
                    }
                    t.bboxSouth != null && t.bboxNorth != null && t.bboxWest != null && t.bboxEast != null -> {
                        val cLat = (t.bboxSouth + t.bboxNorth) / 2.0
                        val cLng = (t.bboxWest + t.bboxEast) / 2.0
                        GeoUtils.haversineMeters(userLat, userLng, cLat, cLng)
                    }
                    else -> Double.MAX_VALUE
                }

                if (distM <= maxRadiusMeters) Pair(t, distM) else null
            }.sortedBy { it.second }.map { it.first }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedRegion(region: String?) {
        _selectedRegion.value = region
    }

    fun setLengthFilter(filter: LengthFilter) {
        _lengthFilter.value = filter
    }

    fun setOvernightFilter(filter: OvernightFilter) {
        _overnightFilter.value = filter
        _sheltersUndervejs.value = (filter == OvernightFilter.SHELTERS)
        _friTeltningOnly.value = (filter == OvernightFilter.FRI_TELTNING)
    }

    fun toggleFlerdagesOnly() {
        _flerdagesOnly.value = !_flerdagesOnly.value
    }

    fun setFlerdagesOnly(enabled: Boolean) {
        _flerdagesOnly.value = enabled
    }

    fun toggleSheltersUndervejs() {
        _sheltersUndervejs.value = !_sheltersUndervejs.value
    }

    fun toggleFriTeltningOnly() {
        _friTeltningOnly.value = !_friTeltningOnly.value
    }

    fun setTrailSort(sort: TrailSort) {
        _trailSort.value = sort
        if (sort != TrailSort.NEAREST) _sortPlace.value = null
    }

    /** "Ruter nær <sted>" from search: sort by distance from that place. */
    fun showTrailsNearPlace(lat: Double, lng: Double, name: String) {
        _sortPlace.value = SortReference(lat, lng, name)
        _trailSort.value = TrailSort.NEAREST
        _searchQuery.value = ""
    }

    fun clearSortPlace() {
        _sortPlace.value = null
        if (_userLocation.value == null) _trailSort.value = TrailSort.STANDARD
    }

    /** "Nulstil" in the Filtre sheet: the filters that live in the sheet. */
    fun resetSheetFilters() {
        _overnightFilter.value = OvernightFilter.ALL
        _flerdagesOnly.value = false
        _sheltersUndervejs.value = false
        _friTeltningOnly.value = false
    }

    fun clearAllFilters() {
        _searchQuery.value = ""
        _selectedRegion.value = null
        _lengthFilter.value = LengthFilter.ALL
        _overnightFilter.value = OvernightFilter.ALL
        _flerdagesOnly.value = false
        _sheltersUndervejs.value = false
        _friTeltningOnly.value = false
    }

    fun toggleBookmark(trailId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val isCurrentlySaved = savedTrailIds.value.contains(trailId)
            if (isCurrentlySaved) {
                repository.unsaveTrail(trailId)
            } else {
                repository.saveTrail(trailId)
            }
        }
    }

    fun selectTrailForPeek(trail: TrailEntity?) {
        _selectedTrailForPeek.value = trail
    }

    // --- Phase 7b: Shelters Near Me (< 10 km) ---
    private val _nearbySpots = MutableStateFlow<List<com.example.data.model.NearbyOvernightSpot>>(emptyList())
    val nearbySpots: StateFlow<List<com.example.data.model.NearbyOvernightSpot>> = _nearbySpots.asStateFlow()

    private val _isSearchingNearby = MutableStateFlow(false)
    val isSearchingNearby: StateFlow<Boolean> = _isSearchingNearby.asStateFlow()

    private val _showNearbySheet = MutableStateFlow(false)
    val showNearbySheet: StateFlow<Boolean> = _showNearbySheet.asStateFlow()

    private val _isNearbyUsingMapCenter = MutableStateFlow(false)
    val isNearbyUsingMapCenter: StateFlow<Boolean> = _isNearbyUsingMapCenter.asStateFlow()

    fun setShowNearbySheet(show: Boolean) {
        _showNearbySheet.value = show
    }

    fun findNearbyOvernights(lat: Double, lng: Double, isMapCenter: Boolean = false) {
        viewModelScope.launch {
            _isSearchingNearby.value = true
            _isNearbyUsingMapCenter.value = isMapCenter
            _showNearbySheet.value = true
            val spots = repository.getNearbyOvernightSpots(lat, lng, 10.0)
            _nearbySpots.value = spots
            _isSearchingNearby.value = false
        }
    }

    // --- Phase 13: Map Layers & Marked Routes ---
    val mapLayersState: StateFlow<com.example.data.local.MapLayersState> = settingsRepository.mapLayersFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            settingsRepository.currentSettingsSnapshot().mapLayers
        )

    private val _showLayersSheet = MutableStateFlow(false)
    val showLayersSheet: StateFlow<Boolean> = _showLayersSheet.asStateFlow()

    private val _selectedMarkedRoute = MutableStateFlow<com.example.data.model.MarkedRouteDto?>(null)
    val selectedMarkedRoute: StateFlow<com.example.data.model.MarkedRouteDto?> = _selectedMarkedRoute.asStateFlow()

    fun setShowLayersSheet(show: Boolean) {
        _showLayersSheet.value = show
    }

    fun selectMarkedRoute(route: com.example.data.model.MarkedRouteDto?) {
        _selectedMarkedRoute.value = route
    }

    fun setBaseMap(type: com.example.data.local.BaseMapType) {
        viewModelScope.launch {
            settingsRepository.setBaseMap(type)
        }
    }

    fun setOverlayMarkedRoutes(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayMarkedRoutes(enabled)
        }
    }

    fun setOverlayAccess(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayAccess(enabled)
        }
    }

    fun setOverlayShelters(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayShelters(enabled)
        }
    }

    fun setOverlayFriTeltning(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayFriTeltning(enabled)
        }
    }

    fun setOverlayWater(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayWater(enabled)
        }
    }

    fun setOverlayToilets(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayToilets(enabled)
        }
    }

    fun setOverlayShops(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayShops(enabled)
        }
    }

    fun setOverlayTransport(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayTransport(enabled)
        }
    }

    fun setOverlayMyPoints(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOverlayMyPoints(enabled)
        }
    }

    suspend fun saveMarkedRouteAsTrail(markedRoute: com.example.data.model.MarkedRouteDto): Result<TrailEntity> {
        return repository.saveMarkedRouteAsTrail(markedRoute)
    }
}
