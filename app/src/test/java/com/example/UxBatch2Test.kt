package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.FirstTimeTip
import com.example.ui.components.TipIds
import com.example.ui.screens.HowToGuideScreen
import com.example.ui.screens.OvernightChoice
import com.example.ui.screens.WelcomeChoices
import com.example.ui.screens.WelcomeFlowScreen
import com.example.ui.screens.nearestWelcomeDailyKm
import com.example.ui.screens.planner.PlannerCoachMarksOverlay
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.WindowSizeClass
import com.example.ui.viewmodel.RouteBuilderState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** UX batch 2 – welcome & guidance. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class UxBatch2Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")

    @Test
    fun welcome_preferencesAreReturned_andLocationCanBeSkipped() {
        var result: Pair<WelcomeChoices, Boolean>? = null
        compose.setContent {
            DanskStiTheme {
                WelcomeFlowScreen(
                    initialDailyTargetKm = 15.0,
                    initialOvernight = setOf(OvernightChoice.SHELTER, OvernightChoice.TENT),
                    onFinish = { c, guide -> result = c to guide }
                )
            }
        }
        compose.onNodeWithText("Velkommen til Dansk Sti").assertExists()
        compose.onNodeWithTag("welcome_next").performClick()
        compose.onNodeWithText("Hvordan vandrer du?").assertExists()
        compose.onNodeWithTag("welcome_daily_km_20").performClick()
        compose.onNodeWithTag("welcome_overnight_tent").performClick()
        compose.onNodeWithTag("welcome_overnight_indoor").performClick()
        compose.onNodeWithTag("welcome_next").performClick()
        compose.onNodeWithText("Find ruter tæt på dig").assertExists()
        compose.onNodeWithTag("welcome_location_not_now").performClick()
        assertEquals(WelcomeChoices(20.0, setOf(OvernightChoice.SHELTER, OvernightChoice.INDOOR)) to false, result)
    }

    @Test
    fun welcome_skipKeepsCurrentChoices_andGuideIsOneTapAway() {
        val results = mutableListOf<Pair<WelcomeChoices, Boolean>>()
        compose.setContent {
            DanskStiTheme {
                WelcomeFlowScreen(initialDailyTargetKm = 23.0, initialOvernight = emptySet(), onFinish = { c, g -> results += c to g })
            }
        }
        compose.onNodeWithTag("welcome_skip").performClick()
        assertEquals(WelcomeChoices(25.0, emptySet()) to false, results.single())
        assertEquals(15, nearestWelcomeDailyKm(17.0))
        assertEquals(10, nearestWelcomeDailyKm(4.0))
    }

    @Test
    fun firstOpen_showsWelcome_andSavesTheChoices() {
        val repo = DanskStiApp.getSettingsRepository(app)
        runBlocking {
            repo.setHasSeenHowToGuide(false)
            repo.setDailyTargetKm(15.0)
            repo.setOverlayAccommodation(false)
        }
        compose.setContent {
            DanskStiTheme(darkTheme = false, windowSizeClass = WindowSizeClass.compute(380.dp, 760.dp)) { DanskStiAppRoot() }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("welcome_flow").assertExists()
        compose.onNodeWithTag("how_to_guide_screen").assertDoesNotExist()
        compose.onNodeWithTag("welcome_next").performClick()
        compose.onNodeWithTag("welcome_daily_km_10").performClick()
        compose.onNodeWithTag("welcome_overnight_indoor").performClick()
        compose.onNodeWithTag("welcome_next").performClick()
        compose.onNodeWithTag("welcome_location_not_now").performClick()
        compose.waitUntil(5_000) { repo.currentSettingsSnapshot().hasSeenHowToGuide }
        compose.waitForIdle()
        val s = repo.currentSettingsSnapshot()
        assertEquals(10.0, s.dailyTargetKm, 0.0)
        assertTrue(s.mapLayers.showAccommodation)
        compose.onNodeWithTag("welcome_flow").assertDoesNotExist()
        compose.onNodeWithTag("how_to_guide_screen").assertDoesNotExist()
    }

    @Test
    fun firstTimeTip_showsOnce_andIsRemembered() {
        val repo = DanskStiApp.getSettingsRepository(app)
        runBlocking { repo.setHasSeenHowToGuide(true) }
        compose.setContent {
            DanskStiTheme { Column { FirstTimeTip(tipId = "test_tip", text = "Et tip") } }
        }
        compose.onNodeWithText("Et tip").assertExists()
        compose.onNodeWithTag("first_time_tip_ok_test_tip").performClick()
        compose.waitUntil(5_000) { "test_tip" in repo.currentSettingsSnapshot().seenTips }
        compose.waitForIdle()
        compose.onNodeWithText("Et tip").assertDoesNotExist()
        // Already-seen tips are kept when another is added
        runBlocking { repo.markTipSeen(TipIds.KORT_LAYERS) }
        assertEquals(setOf("test_tip", TipIds.KORT_LAYERS), repo.currentSettingsSnapshot().seenTips)
    }

    @Test
    fun firstTimeTip_waitsUntilAfterTheWelcomeFlow() {
        runBlocking { DanskStiApp.getSettingsRepository(app).setHasSeenHowToGuide(false) }
        compose.setContent { DanskStiTheme { Column { FirstTimeTip(tipId = "early_tip", text = "For tidligt") } } }
        compose.onNodeWithText("For tidligt").assertDoesNotExist()
        assertTrue(ui.resolve("screens/TrailDetailContentSection.kt").readText().contains("TipIds.TRAIL_PAGE_OFFLINE"))
        assertTrue(ui.resolve("screens/KortScreen.kt").readText().contains("TipIds.KORT_LAYERS"))
    }

    @Test
    fun guideTopicsStartCollapsed() {
        compose.setContent { DanskStiTheme { HowToGuideScreen(onDismiss = {}) } }
        compose.onNodeWithTag("how_to_card_0").assertExists()
        compose.onNodeWithTag("how_to_step_0_0", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("how_to_card_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("how_to_step_0_0", useUnmergedTree = true).assertExists()
    }

    @Test
    fun plannerTips_showOneAtATime_aboveTheSheet() {
        var step = 0
        compose.setContent {
            DanskStiTheme {
                val state = RouteBuilderState(showCoachMarks = true, coachMarkStep = step)
                PlannerCoachMarksOverlay(uiState = state, onNextStep = { step += 1 }, onDismiss = {})
            }
        }
        compose.onNodeWithTag("coach_mark_tip_0").assertExists()
        compose.onNodeWithTag("coach_mark_tip_1").assertDoesNotExist()
        compose.onNodeWithText("Spring over").assertExists()
        val screen = ui.resolve("screens/RouteBuilderScreen.kt").readText()
        assertTrue(
            "coach card sits in the bottom column, above the toolbar",
            screen.indexOf("PlannerCoachMarksOverlay(") in 0 until screen.indexOf("RouteBuilderFloatingToolbar(")
        )
        assertFalse(ui.resolve("screens/planner/RouteBuilderSelectionAndCoachOverlays.kt").readText().contains("height(26.dp)"))
    }
}
