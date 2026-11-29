package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.TrailRouteNotLoadedCard
import com.example.ui.screens.TrailTabListState
import com.example.ui.screens.TrailTabStateMessage
import com.example.ui.screens.planner.PlannerEmptyState
import com.example.ui.screens.trailTabListState
import com.example.ui.theme.DanskStiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Polish P1 – honest states on the trail page and in the planner. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class PolishP1Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")
    private val res: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("res")

    @Test
    fun tabState_saysNoneOnlyOnceTheRouteIsKnown() {
        assertEquals(TrailTabListState.CONTENT, trailTabListState(hasRouteData = false, isSyncing = true, isEmpty = false))
        assertEquals(TrailTabListState.LOADING, trailTabListState(hasRouteData = false, isSyncing = true, isEmpty = true))
        assertEquals(TrailTabListState.LOADING, trailTabListState(hasRouteData = true, isSyncing = true, isEmpty = true))
        assertEquals(TrailTabListState.ROUTE_PENDING, trailTabListState(hasRouteData = false, isSyncing = false, isEmpty = true))
        assertEquals(TrailTabListState.EMPTY, trailTabListState(hasRouteData = true, isSyncing = false, isEmpty = true))
    }

    @Test
    fun pendingTab_offersToFetchTheRoute_insteadOfSayingNone() {
        var fetched = 0
        compose.setContent {
            DanskStiTheme {
                TrailTabStateMessage(
                    state = TrailTabListState.ROUTE_PENDING,
                    emptyText = app.getString(R.string.ui_traildetailscreen_ingen_vandposter_eller_butik_205),
                    pendingText = app.getString(R.string.trail_detail_supply_after_download),
                    onFetchRoute = { fetched++ }
                )
            }
        }
        compose.onNodeWithTag("trail_tab_route_pending").assertExists()
        compose.onNodeWithTag("trail_tab_empty").assertDoesNotExist()
        compose.onNodeWithText("Hent").performClick()
        assertEquals(1, fetched)
    }

    @Test
    fun routeNotLoadedCard_fetchesOnce_andIsDisabledWhileFetching() {
        var fetched = 0
        compose.setContent {
            DanskStiTheme {
                Column {
                    TrailRouteNotLoadedCard(isFetching = false, onFetchRoute = { fetched++ })
                }
            }
        }
        compose.onNodeWithText("Mere om ruten, når den er hentet").assertExists()
        compose.onNodeWithTag("trail_route_pending_fetch_button").performClick()
        assertEquals(1, fetched)
    }

    @Test
    fun routeNotLoadedCard_whileFetching() {
        compose.setContent { DanskStiTheme { TrailRouteNotLoadedCard(isFetching = true, onFetchRoute = {}) } }
        compose.onNodeWithTag("trail_route_pending_fetch_button").assertIsNotEnabled()
        compose.onNodeWithText("Henter ruten …").assertExists()
    }

    @Test
    fun trailPage_mergesTheUnavailableSections_andHidesUnknowns() {
        val content = ui.resolve("screens/TrailDetailContentSection.kt").readText()
        assertTrue(content.contains("if (!hasRouteData && !isSyncingPois) {\n                                TrailRouteNotLoadedCard("))
        assertFalse(content.contains("explore_region_after_download"))
        assertFalse(content.contains("trail_detail_ascent_after_download"))
        assertTrue(content.contains("if (hasRouteData) {\n                            Box(modifier = Modifier.weight(1f)) {\n                                StatCardItem(label = stringResource(R.string.trail_detail_stat_type)"))
        assertEquals(3, Regex("""trailTabListState\(hasRouteData, isSyncingPois""").findAll(content).count())
        val screen = ui.resolve("screens/TrailDetailScreen.kt").readText()
        assertTrue(screen.contains("trail_route_error_banner"))
        assertFalse(screen.contains("\"Ruten blev ikke fundet i databasen.\""))
    }

    @Test
    fun planner_badgeHintsAndTabs() {
        val sheet = ui.resolve("screens/planner/PlannerBottomSheet.kt").readText()
        assertFalse("the height chips duplicated the tabs", sheet.contains("SheetHeightChip("))
        assertTrue(sheet.contains("if (visibleWaypoints.size >= 2) {\n                        com.example.ui.components.StiBadge("))
        assertTrue(sheet.contains("R.string.planner_empty_hint_trail_loading"))
        assertFalse(ui.resolve("viewmodel/RouteBuilderModels.kt").readText().contains("routeEngineModeLabel"))
        assertFalse(ui.resolve("screens/RouteBuilderTopAndToolbars.kt").readText().contains("btn_toggle_access_layer"))
        assertEquals("Offline rute", app.getString(R.string.planner_route_badge_offline))
        assertFalse(app.getString(R.string.planner_empty_hint_trail_loading).contains("Tryk på kortet"))
    }

    @Test
    fun plannerEmptyState_rendersTitleAndBody() {
        compose.setContent {
            DanskStiTheme {
                PlannerEmptyState(
                    icon = Icons.Rounded.CalendarMonth,
                    title = app.getString(R.string.planner_days_empty_title),
                    body = app.getString(R.string.planner_add_two_points_hint),
                    testTag = "planner_days_empty_state"
                )
            }
        }
        compose.onNodeWithText("Din dagsplan vises her").assertExists()
        compose.onNodeWithTag("planner_days_empty_state").assertExists()
    }

    @Test
    fun newStrings_areTranslated() {
        val keys = listOf(
            "trail_route_error_banner_hint", "trail_detail_not_found", "trail_route_pending_title", "trail_route_pending_body",
            "trail_route_pending_fetch", "trail_route_pending_fetching", "trail_route_pending_fetch_short", "trail_transport_after_download",
            "planner_route_badge_offline", "planner_route_badge_online", "planner_empty_hint_trail_loading", "planner_empty_hint_trail_failed",
            "planner_days_empty_title", "planner_route_empty_title", "planner_elevation_empty_title"
        )
        for (dir in listOf("values", "values-en", "values-de")) {
            val xml = res.resolve("$dir/strings.xml").readText()
            for (k in keys) assertTrue("$k missing in $dir", xml.contains("name=\"$k\""))
        }
        for (removed in listOf("planner_sheet_chip_map", "trail_detail_ascent_after_download", "ui_traildetailscreen_tjek_internetforbindelsen_fo_191")) {
            assertFalse(res.resolve("values/strings.xml").readText().contains("name=\"$removed\""))
        }
    }
}
