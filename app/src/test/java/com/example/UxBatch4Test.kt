package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.ui.map.DanskStiMapStandardButtonsColumn
import com.example.ui.navigation.MapPoiItem
import com.example.ui.navigation.PoiClusterOverlay
import com.example.ui.screens.RouteBuilderFloatingToolbar
import com.example.ui.screens.planner.PlannerSheetActionButtonGrid
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.RouteBuilderState
import com.example.ui.viewmodel.RouteBuilderViewModel
import com.example.util.routing.RouteWaypoint
import com.example.util.MapIconUtils
import com.example.util.routing.WaypointRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** UX batch 4 – calmer maps and planner. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class UxBatch4Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")

    private val twoPoints = listOf(
        RouteWaypoint(id = "a", lat = 56.10, lng = 9.50, role = WaypointRole.START, name = "Start"),
        RouteWaypoint(id = "b", lat = 56.20, lng = 9.60, role = WaypointRole.END, name = "Slut")
    )

    @Test
    fun countryZoomShowsNoPoiBubbles_butKeepsMyPoints() {
        val items = listOf(
            MapPoiItem("s", "shelter", "Shelter", lat = 56.0, lng = 10.0),
            MapPoiItem("w", "water", "Vand", lat = 56.1, lng = 10.1),
            MapPoiItem("m", "my_point", "Mit punkt", lat = 56.2, lng = 10.2)
        )
        assertEquals(listOf("m"), PoiClusterOverlay.visibleAt(7.0, items).map { it.id })
        assertEquals(3, PoiClusterOverlay.visibleAt(PoiClusterOverlay.HIDE_BELOW_ZOOM, items).size)
        assertEquals("type icons from zoom 12", 12.0, PoiClusterOverlay.CLUSTER_BELOW_ZOOM, 0.0)
    }

    @Test
    fun clusterDiscsAreSmallerAndQuiet() {
        val density = app.resources.displayMetrics.density
        val small = MapIconUtils.getClusterCountDrawable(app, 7)
        val large = MapIconUtils.getClusterCountDrawable(app, 241)
        assertTrue(small.intrinsicWidth <= (28 * density).toInt() + 1)
        assertTrue(large.intrinsicWidth <= (38 * density).toInt() + 1)
        // A white disc with a thin outline, not the old solid green (Robolectric doesn't rasterise, so read the source)
        val icons = File(ui.parentFile, "util/MapIconUtils.kt").readText()
        val fn = icons.substringAfter("fun getClusterCountDrawable").substringBefore("private fun ")
        assertTrue(fn.contains("// White disc") && fn.contains("color = android.graphics.Color.WHITE") && fn.contains("strokeWidth = 1.2f * density"))
    }

    @Test
    fun sosHasItsOwnButtonUnderTheMapButtons() {
        compose.setContent {
            DanskStiTheme {
                Box(Modifier.fillMaxSize()) {
                    DanskStiMapStandardButtonsColumn(
                        controlsTopPadding = androidx.compose.ui.unit.Dp(16f),
                        controlsEndPadding = androidx.compose.ui.unit.Dp(16f),
                        layersButtonTestTag = "layers",
                        compassButtonTestTag = "compass",
                        myLocationButtonTestTag = "loc",
                        extraControls = { Text("SOS", modifier = Modifier.testTag("extra")) },
                        currentBearing = 0f,
                        isRequestingCurrentLocation = false,
                        onOpenLayersSheet = {},
                        onResetCompass = {},
                        onMyLocationButtonClick = {}
                    )
                }
            }
        }
        assertTrue(compose.onNodeWithTag("extra").getBoundsInRoot().top >= compose.onNodeWithTag("loc").getBoundsInRoot().bottom)
        val kort = ui.resolve("screens/KortScreen.kt").readText()
        assertTrue(kort.contains("KortSosButton(onClick = { showKortSos = true }, testTag = \"kort_tool_sos\")"))
        assertEquals("four tools share the row", 4, Regex("""(?<!fun )KortFloatingToolButton\(\s*\n\s*icon""").findAll(kort).count())
    }

    @Test
    fun emptyPlanner_showsOnlyWhatCanBeUsed() {
        val vm = RouteBuilderViewModel(app)
        compose.setContent {
            DanskStiTheme {
                androidx.compose.foundation.layout.Column {
                    RouteBuilderFloatingToolbar(uiState = RouteBuilderState(), visibleWaypoints = emptyList(), viewModel = vm, onOpenSaveDialog = {})
                    PlannerSheetActionButtonGrid(
                        uiState = RouteBuilderState(), visibleWaypointsCount = 0,
                        onSuggestOvernightStops = {}, onStartNavigation = {}, onOpenTripSettings = {},
                        onOpenRundturDialog = {}, onOpenNearestPoiDialog = {}, onShareRoute = {}
                    )
                }
            }
        }
        for (hidden in listOf("btn_undo", "btn_redo", "btn_reverse_route", "btn_close_route_loop", "btn_out_and_back", "btn_overnight_tool", "btn_find_overnight", "btn_start_planned_navigation", "btn_share_route_sheet")) {
            compose.onNodeWithTag(hidden).assertDoesNotExist()
        }
        compose.onNodeWithTag("btn_toggle_leg_mode").assertExists()
        compose.onNodeWithTag("btn_save_route").assertIsNotEnabled()
        compose.onNodeWithTag("btn_open_rundtur").assertExists()
        compose.onNodeWithTag("btn_open_nearest_poi").assertExists()
    }

    @Test
    fun plannerWithARoute_showsTheRouteTools() {
        val vm = RouteBuilderViewModel(app)
        val state = RouteBuilderState(waypoints = twoPoints, canUndo = true)
        compose.setContent {
            DanskStiTheme {
                androidx.compose.foundation.layout.Column {
                    RouteBuilderFloatingToolbar(uiState = state, visibleWaypoints = twoPoints, viewModel = vm, onOpenSaveDialog = {})
                    PlannerSheetActionButtonGrid(
                        uiState = state, visibleWaypointsCount = 2,
                        onSuggestOvernightStops = {}, onStartNavigation = {}, onOpenTripSettings = {},
                        onOpenRundturDialog = {}, onOpenNearestPoiDialog = {}, onShareRoute = {}
                    )
                }
            }
        }
        for (shown in listOf("btn_undo", "btn_redo", "btn_reverse_route", "btn_find_overnight", "btn_start_planned_navigation", "btn_share_route_sheet")) {
            compose.onNodeWithTag(shown).assertExists()
        }
    }

    @Test
    fun sheetNames_andNoZeroSummaryOnAnEmptyRoute() {
        assertEquals("Rute", app.getString(R.string.planner_sheet_chip_map))
        val sheet = ui.resolve("screens/planner/PlannerBottomSheet.kt").readText()
        assertTrue(sheet.contains("if (visibleWaypoints.size >= 2) {") && sheet.contains("planner_empty_hint"))
        assertTrue(app.getString(R.string.planner_empty_hint_first_point).startsWith("Tryk på kortet"))
        assertFalse(app.getString(R.string.planner_empty_hint_first_point).contains("ukendt"))
    }
}
