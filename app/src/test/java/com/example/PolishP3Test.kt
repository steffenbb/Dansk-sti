package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.HapticFeedbackHelper
import com.example.ui.components.HapticKind
import com.example.ui.screens.RoundActionButton
import com.example.ui.theme.DanskStiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Polish P3 – haptic and visual feedback on the actions that matter. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class PolishP3Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val ui: File = main.resolve("java/com/example/ui")
    private fun src(path: String) = ui.resolve(path).readText()

    @Before
    fun reset() = HapticFeedbackHelper.resetForTesting()

    @Test
    fun roundAction_isFelt_withTheKindItAsksFor() {
        var clicks = 0
        compose.setContent {
            DanskStiTheme {
                RoundActionButton(
                    icon = Icons.Rounded.Bookmark, label = "Gem", tint = androidx.compose.ui.graphics.Color.Unspecified,
                    onClick = { clicks++ }, testTag = "action_save_trail", haptic = HapticKind.CONFIRM, popWhen = false
                )
            }
        }
        compose.onNodeWithTag("action_save_trail").performClick()
        assertEquals(1, clicks)
        assertEquals(HapticKind.CONFIRM, HapticFeedbackHelper.lastKindForTesting)
        assertEquals("action_save_trail", HapticFeedbackHelper.lastEventReason)
    }

    @Test
    fun navigationControls_areFelt_andSosIsHeavy() {
        val stats = src("screens/NavigationStatsAndDrawer.kt")
        for (call in listOf("viewModel.cycleMapMode()", "viewModel.toggleBatterySaver()", "onSetShowNavMenu(true)", "onToggleDrawerExpanded()")) {
            assertTrue(call, stats.contains("hapticClick { $call }"))
        }
        assertTrue(stats.contains("hapticClick(com.example.ui.components.HapticKind.CONFIRM) { viewModel.togglePause() }"))
        assertTrue(stats.contains("hapticClick(com.example.ui.components.HapticKind.HEAVY) { viewModel.setSosSheet(true) }"))
        val overlays = src("screens/NavigationBatteryAndSosOverlays.kt")
        assertTrue(overlays.contains("hapticClick(com.example.ui.components.HapticKind.HEAVY) { onOpenSos() }"))
        assertTrue(overlays.contains("hapticClick(com.example.ui.components.HapticKind.CONFIRM) { viewModel.stopForToday() }"))
        assertFalse(overlays.contains("onClick = onRerouteBack,"))
        assertFalse(src("screens/NavigationCueAndOffRouteBanners.kt").contains("onClick = onTakeDetour,"))
    }

    @Test
    fun failures_andDeletes_areFelt() {
        val planner = src("screens/planner/PlannerFailureHaptics.kt")
        assertTrue(src("screens/RouteBuilderScreen.kt").contains("PlannerFailureHaptics(uiState.failedLegs.size, uiState.trailGeometryDownloadFailed)"))
        assertTrue(planner.contains("haptics(HapticKind.REJECT, \"leg_failed\")") && planner.contains("haptics(HapticKind.REJECT, \"trail_route_failed\")"))
        val saved = src("screens/SavedPlansScreen.kt")
        assertTrue(saved.contains("deleteHaptics(com.example.ui.components.HapticKind.REJECT, \"deleted_with_undo\")"))
        assertEquals(2, Regex("""hapticClick\(com\.example\.ui\.components\.HapticKind\.REJECT\)""").findAll(src("screens/SavedPlansDialogs.kt")).count())
        assertTrue(src("screens/OfflineTrailsScreen.kt").contains("hapticClick(com.example.ui.components.HapticKind.REJECT)"))
    }

    @Test
    fun kortTools_tick_andSavingAPointConfirms_inTheAppLanguage() {
        val kort = src("screens/KortScreen.kt")
        assertEquals(3, Regex("""onClick = com\.example\.ui\.components\.hapticClick \{""").findAll(kort).count())
        assertTrue(kort.contains("HapticKind.CONFIRM, \"save_custom_waypoint\""))
        assertFalse(kort.contains("\"Gemt fra Kort\""))
        assertFalse(kort.contains("gemt i Mine ture\")"))
        assertEquals("Punkt “Bålplads” gemt i Mine ture", app.getString(R.string.kort_save_point_saved_fmt, "Bålplads"))
    }

    @Test
    fun trailPage_saveButtonPops_andUndoLabelsAreTranslated() {
        val content = src("screens/TrailDetailContentSection.kt")
        assertTrue(content.contains("popWhen = isSaved"))
        assertTrue(content.contains("hapticClick(com.example.ui.components.HapticKind.CONFIRM) {\n                        viewModel.startTrailNow"))
        val saved = src("screens/SavedPlansScreen.kt")
        assertFalse(saved.contains("\"Dag \${rec.dayNumber}\""))
        assertFalse(saved.contains("\"Foto (\${wp.name})\""))
        assertEquals("Dag 3", app.getString(R.string.undo_item_day_fmt, 3))
        for (dir in listOf("values-en", "values-de")) {
            val xml = main.resolve("res/$dir/strings.xml").readText()
            for (k in listOf("undo_item_photo_fmt", "undo_item_day_fmt", "kort_save_point_note", "kort_save_point_saved_fmt")) {
                assertTrue("$k in $dir", xml.contains("name=\"$k\""))
            }
        }
    }
}
