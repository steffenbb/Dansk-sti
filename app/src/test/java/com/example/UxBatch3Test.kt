package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.TrailEntity
import com.example.data.model.TripPlanEntity
import com.example.data.model.TripProgressEntity
import com.example.data.remote.GroupedSearchResults
import com.example.data.remote.PlaceSearchResult
import com.example.data.repository.TrailPhotoRepository
import com.example.ui.components.DenmarkOutline
import com.example.ui.components.GroupedPlaceSearchDropdown
import com.example.ui.screens.ExploreFilterRow
import com.example.ui.screens.FEATURED_TRAIL_COUNT
import com.example.ui.screens.FeaturedTrailsSection
import com.example.ui.screens.ResumeTripCard
import com.example.ui.screens.SavedPlansScreen
import com.example.ui.screens.TrailCard
import com.example.ui.screens.activeSheetFilterCount
import com.example.ui.screens.featuredTrails
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.ExploreViewModel
import com.example.ui.viewmodel.ResumableTrip
import com.example.ui.viewmodel.SortReference
import com.example.ui.viewmodel.TrailSort
import com.example.ui.viewmodel.TrailSorting
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** UX batch 3 – finding what matters. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class UxBatch3Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example")

    // Real places: Svendborg area (Øhavsstien), Viborg area (Hærvejen), Bornholm
    private val fyn = TrailEntity(id = "a", name = "Øhavsstien", bboxSouth = 54.8, bboxNorth = 55.2, bboxWest = 10.0, bboxEast = 10.9)
    private val jylland = TrailEntity(id = "b", name = "Hærvejen", bboxSouth = 54.8, bboxNorth = 57.0, bboxWest = 9.0, bboxEast = 9.6)
    private val bornholm = TrailEntity(id = "c", name = "Bornholm rundt", bboxSouth = 54.98, bboxNorth = 55.3, bboxWest = 14.68, bboxEast = 15.16)
    private val noBox = TrailEntity(id = "d", name = "Ærø rundt")

    @Test
    fun sorting_nearestShortestLongestSheltersAndDanishAlphabet() {
        val trails = listOf(jylland, bornholm, noBox, fyn)
        val km = mapOf("a" to 218.0, "b" to 645.0, "c" to 0.0, "d" to 30.0)
        val shelters = mapOf("a" to 84, "b" to 40, "c" to 12, "d" to 0)
        fun sorted(s: TrailSort, ref: SortReference? = null) =
            TrailSorting.sort(trails, s, ref, { km[it.id] ?: 0.0 }, { shelters[it.id] ?: 0 }).map { it.id }

        assertEquals(listOf("b", "c", "d", "a"), sorted(TrailSort.STANDARD))
        // From Svendborg (55.06, 10.61): Øhavsstien contains it, Bornholm is furthest, no box last
        assertEquals(listOf("a", "b", "c", "d"), sorted(TrailSort.NEAREST, SortReference(55.06, 10.61, "Svendborg")))
        assertEquals(listOf("b", "c", "d", "a"), sorted(TrailSort.NEAREST, null))
        // Unknown length (c) last in both directions
        assertEquals(listOf("d", "a", "b", "c"), sorted(TrailSort.SHORTEST))
        assertEquals(listOf("b", "a", "d", "c"), sorted(TrailSort.LONGEST))
        assertEquals(listOf("a", "b", "c", "d"), sorted(TrailSort.MOST_SHELTERS))
        // Æ and Ø after the Latin letters
        assertEquals(listOf("c", "b", "d", "a"), sorted(TrailSort.NAME))
        assertEquals(0.0, TrailSorting.distanceToTrailKm(fyn, 55.06, 10.61)!!, 0.0)
        assertNull(TrailSorting.distanceToTrailKm(noBox, 55.0, 10.0))
    }

    @Test
    fun viewModel_trailsNearAPlace_andSheetReset() = runBlocking {
        val vm = ExploreViewModel(app)
        vm.setSearchQuery("Svendborg")
        vm.showTrailsNearPlace(55.06, 10.61, "Svendborg")
        assertEquals(TrailSort.NEAREST, vm.trailSort.value)
        assertEquals("Svendborg", vm.sortPlace.value?.name)
        assertEquals("", vm.searchQuery.value)
        vm.setTrailSort(TrailSort.NAME)
        assertNull("another sort drops the place", vm.sortPlace.value)

        vm.toggleSheltersUndervejs(); vm.toggleFlerdagesOnly()
        assertEquals(2, activeSheetFilterCount(vm.flerdagesOnly.value, vm.sheltersUndervejs.value, vm.friTeltningOnly.value))
        vm.setSelectedRegion("Fyn & Øerne")
        vm.resetSheetFilters()
        assertFalse(vm.sheltersUndervejs.value || vm.flerdagesOnly.value)
        assertEquals("Region is not in the sheet", "Fyn & Øerne", vm.selectedRegion.value)
    }

    @Test
    fun filterRow_moreFiltersLiveInASheetWithACount() {
        val vm = ExploreViewModel(app)
        compose.setContent {
            DanskStiTheme { ExploreFilterRow(viewModel = vm, showNearbySheet = false, hasLocation = false, resultCount = 12, onNearMe = {}) }
        }
        compose.onNodeWithTag("filter_chip_shelters").assertDoesNotExist()
        compose.onNodeWithTag("filter_chip_more").performClick()
        compose.onNodeWithTag("explore_filter_sheet").assertExists()
        compose.onNodeWithTag("filter_chip_shelters").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Filtre (1)").assertExists()
        compose.onNodeWithText("Vis 12 ruter").assertExists()
        compose.onNodeWithTag("explore_filter_reset").performClick()
        compose.waitForIdle()
        assertFalse(vm.sheltersUndervejs.value)
    }

    @Test
    fun sortMenu_nearestNeedsALocation() {
        val vm = ExploreViewModel(app)
        compose.setContent {
            DanskStiTheme { ExploreFilterRow(viewModel = vm, showNearbySheet = false, hasLocation = false, resultCount = 3, onNearMe = {}) }
        }
        compose.onNodeWithTag("filter_chip_sort").performClick()
        compose.onNodeWithTag("sort_option_nearest").performClick()
        assertEquals("disabled without location", TrailSort.STANDARD, vm.trailSort.value)
        compose.onNodeWithTag("sort_option_longest").performClick()
        assertEquals(TrailSort.LONGEST, vm.trailSort.value)
    }

    @Test
    fun placeSearch_offersTrailsNearHere_onlyWhereWired() {
        val results = GroupedSearchResults(query = "Svendborg", places = listOf(PlaceSearchResult("Svendborg", 55.06, 10.61, type = "town")))
        var near: String? = null
        compose.setContent {
            DanskStiTheme {
                androidx.compose.foundation.layout.Column {
                    GroupedPlaceSearchDropdown(groupedResults = results, onSelectRouteOrTrail = {}, onRouteHere = { _, _, _ -> }, onAddAsPoint = { _, _, _ -> }, onShowOnMap = { _, _, _ -> }, onTrailsNearHere = { _, _, name -> near = name })
                }
            }
        }
        compose.onNodeWithTag("search_place_trails_near_0").performClick()
        assertEquals("Svendborg", near)
        // Kort's dropdown passes no callback, so it keeps its three actions
        assertFalse(main.resolve("ui/screens/KortScreen.kt").readText().contains("onTrailsNearHere"))
    }

    @Test
    fun denmarkOutline_isRealGeometry_andCardsUseIt() {
        val polys = DenmarkOutline.polygons(app)
        assertTrue(polys.size >= 10)
        val pts = polys.flatten()
        assertTrue(pts.all { (lon, lat) -> lon in DenmarkOutline.WEST..DenmarkOutline.EAST && lat in DenmarkOutline.SOUTH..DenmarkOutline.NORTH })
        assertTrue("Bornholm is included", pts.any { it.first > 14.7 })
        assertTrue(app.assets.open("catalogue/denmark_outline.json").bufferedReader().readText().contains("Natural Earth"))
        assertFalse(main.resolve("ui/components/CommonComponents.kt").readText().contains("fun TrailGeometryThumbnail"))

        compose.setContent {
            DanskStiTheme { TrailCard(trail = fyn, points = null, sheltersCount = 84, friTeltningCount = 8, dailyTargetKm = 15.0, onClick = {}) }
        }
        compose.onNodeWithTag("trail_card_locator_a", useUnmergedTree = true).assertExists()
    }

    @Test
    fun featured_followsThePhotoCatalogue() {
        val ids = TrailPhotoRepository(app).bundledPhotoTrailIds()
        assertEquals("trail_ohavsstien", ids.first())
        val all = ids.reversed().map { TrailEntity(id = it, name = it) } + TrailEntity(id = "no_photo", name = "x")
        val featured = featuredTrails(all, ids)
        assertEquals(FEATURED_TRAIL_COUNT, featured.size)
        assertEquals(ids.take(FEATURED_TRAIL_COUNT), featured.map { it.id })
        assertTrue(featuredTrails(all, emptyList()).isEmpty())

        compose.setContent { DanskStiTheme { FeaturedTrailsSection(trails = listOf(TrailEntity(id = "trail_ohavsstien", name = "Øhavsstien", osmRelationId = 1202410L)), onTrailClick = {}) } }
        compose.onNodeWithText("Udvalgte ruter").assertExists()
        compose.onNodeWithText("ca. 218 km", substring = true).assertExists()
    }

    @Test
    fun mineTure_emptyLibraryHasOneClearStart() {
        var explored = false
        compose.setContent { DanskStiTheme { SavedPlansScreen(onTrailClick = {}, onStartNavigation = {}, onExploreTrails = { explored = true }) } }
        compose.waitForIdle()
        compose.onNodeWithTag("empty_plans_action_button").assertExists()
        compose.onNodeWithTag("fab_new_custom_route").assertDoesNotExist()
        compose.onNodeWithTag("library_tab_ture").assertDoesNotExist()
        compose.onNodeWithTag("library_tab_offline").assertExists()
        compose.onNodeWithTag("empty_library_explore_button").performClick()
        assertTrue(explored)
        // The resume card and offline row scroll with every list (small screens keep the list height)
        val src = main.resolve("ui/screens/SavedPlansScreen.kt").readText()
        assertEquals(5, Regex("""libraryHeaderItems\(\)\n""").findAll(src).count())
    }

    @Test
    fun mineTure_unfinishedTripCanBeContinued() = runBlocking {
        val dao = app.database.dao()
        val planId = dao.insertTripPlan(TripPlanEntity(trailId = "trail_ohavsstien", trailName = "Øhavsstien", startKm = 0.0, endKm = 218.0, isReverse = false, totalDistanceKm = 218.0, targetDays = 9, overnightType = "SHELTER", preferredDailyKm = 24.0, stagesJson = "[]"))
        dao.saveTripProgress(TripProgressEntity(planId = planId, currentDay = 2, distanceWalkedTodayKm = 3.0, totalDistanceWalkedKm = 27.0, currentSnappedLat = 55.0, currentSnappedLng = 10.6, remainingDistanceTripKm = 191.0, remainingDistanceTodayKm = 21.0))
        val latest = dao.getLatestUnfinishedTripProgressFlow().first()
        assertEquals(planId, latest?.planId)

        var continued = -1L
        val plan = dao.getTripPlanById(planId)!!
        compose.setContent { DanskStiTheme { ResumeTripCard(trip = ResumableTrip(plan, latest!!), onContinue = { continued = planId }) } }
        compose.onNodeWithText("Fortsæt Øhavsstien").assertExists()
        compose.onNodeWithText("Dag 2 af 9 · 191 km tilbage").assertExists()
        compose.onNodeWithTag("library_resume_trip_button").performClick()
        assertEquals(planId, continued)

        dao.saveTripProgress(latest!!.copy(isCompleted = true))
        assertNull("finished trips are not offered", dao.getLatestUnfinishedTripProgressFlow().first())
    }
}
