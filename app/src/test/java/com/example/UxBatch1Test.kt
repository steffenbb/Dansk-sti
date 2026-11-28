package com.example

import android.app.Application
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.TrailEntity
import com.example.data.repository.CatalogueLengths
import com.example.ui.components.AdaptiveActionRow
import com.example.ui.components.OfflineBanner
import com.example.ui.screens.ProfileStatisticsSectionCard
import com.example.ui.screens.TrailCard
import com.example.ui.theme.DanskStiTheme
import com.example.util.HikingStatisticsSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

/** UX batch 1 – first impressions. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class UxBatch1Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")

    private val ohavsstien = TrailEntity(id = "trail_ohavsstien", name = "Øhavsstien", osmRelationId = 1202410L)

    @Test
    fun catalogueLengths_areEstimatesUntilTheRouteIsDownloaded() {
        CatalogueLengths.resetForTesting()
        val est = CatalogueLengths.lengthFor(ohavsstien, app)
        assertEquals(217.8, est.km, 0.05)
        assertTrue(est.isEstimate)
        // A first-launch catalogue copy in computedWalkingKm is still an estimate
        assertTrue(CatalogueLengths.lengthFor(ohavsstien.copy(computedWalkingKm = 217.8), app).isEstimate)
        val measured = CatalogueLengths.lengthFor(ohavsstien.copy(isGeometryDownloaded = true, computedWalkingKm = 221.4), app)
        assertEquals(221.4, measured.km, 0.0)
        assertFalse(measured.isEstimate)
        val unknown = CatalogueLengths.lengthFor(TrailEntity(id = "trail_not_in_catalogue", name = "X"), app)
        assertFalse(unknown.isKnown)
        assertEquals(mapOf("a" to 12.5), CatalogueLengths.parse("""{"trails":[{"id":"a","computedWalkingKm":12.5},{"id":"b","computedWalkingKm":0},{"computedWalkingKm":3}]}"""))
        assertTrue(CatalogueLengths.estimates(app).size >= 40)
    }

    @Test
    fun trailCard_showsTheEstimatedLengthBeforeDownload() {
        compose.setContent {
            DanskStiTheme { TrailCard(trail = ohavsstien, points = null, sheltersCount = 84, friTeltningCount = 8, dailyTargetKm = 15.0, onClick = {}) }
        }
        compose.onNodeWithText("ca. 218 km · ca. 15 dage", substring = true).assertExists()
        compose.onNodeWithText("Længde kendes efter download").assertDoesNotExist()
    }

    @Test
    fun trailPage_neverShowsZeroKmOrZeroGaps() {
        val content = ui.resolve("screens/TrailDetailContentSection.kt").readText()
        assertTrue(content.contains("totalKm <= 0.0 -> stringResource(R.string.value_unknown_dash)"))
        assertTrue(content.contains("trail_detail_supply_after_download"))
        val screen = ui.resolve("screens/TrailDetailScreen.kt").readText()
        assertTrue(screen.contains("points.isEmpty() -> stringResource(R.string.value_unknown_dash)"))
        assertEquals("Hent ruten for at se vand, overnatning og højdemeter undervejs", app.getString(R.string.trail_detail_supply_after_download))
    }

    @Test
    fun explore_noEmptySavedSection_andOfflineIsABanner() {
        val list = ui.resolve("screens/TrailBrowserListAndMapContent.kt").readText()
        assertEquals(2, Regex("""if \(savedTrails\.isNotEmpty\(\)\) \{""").findAll(list).count())
        assertFalse(list.contains("SavedTrailsEmptyCard"))
        assertFalse(ui.resolve("screens/TrailBrowserScreen.kt").readText().contains("OfflineStatusPill("))
        compose.setContent { DanskStiTheme { androidx.compose.foundation.layout.Column { OfflineBanner(visible = true) } } }
        compose.onNodeWithText("Offline – viser gemte data").assertExists()
    }

    @Test
    fun actionRows_stackOnSmallPhonesWithLargeText() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 1.3f)) {
                DanskStiTheme {
                    AdaptiveActionRow(
                        modifier = Modifier.width(296.dp),
                        content = { Text("Slå placering til for at se vandreruter tæt på dig.", modifier = Modifier.testTag("txt")) },
                        action = { Button(onClick = {}, modifier = Modifier.testTag("btn")) { Text("Tillad placering") } }
                    )
                }
            }
        }
        val text = compose.onNodeWithTag("txt").getBoundsInRoot()
        val btn = compose.onNodeWithTag("btn").getBoundsInRoot()
        assertTrue("button under the text", btn.top >= text.bottom)
    }

    @Test
    fun actionRows_stayInOneRowWithRoom() {
        compose.setContent {
            DanskStiTheme {
                AdaptiveActionRow(
                    modifier = Modifier.width(380.dp),
                    content = { Text("Lav en rundtur herfra", modifier = Modifier.testTag("txt")) },
                    action = { Button(onClick = {}, modifier = Modifier.testTag("btn")) { Text("Planlæg") } }
                )
            }
        }
        val text = compose.onNodeWithTag("txt").getBoundsInRoot()
        val btn = compose.onNodeWithTag("btn").getBoundsInRoot()
        assertTrue("side by side", btn.left >= text.right)
    }

    @Test
    fun profile_newUserSeesAnInvitation_notZeros() {
        var explored = false
        compose.setContent {
            DanskStiTheme { ProfileStatisticsSectionCard(stats = HikingStatisticsSummary(), locale = Locale("da", "DK"), onExploreTrails = { explored = true }) }
        }
        compose.onNodeWithText("Din første tur venter").assertExists()
        compose.onNodeWithTag("profile_statistics_card").assertDoesNotExist()
        compose.onNodeWithTag("profile_first_trip_explore_button").performClickCompat()
        assertTrue(explored)
    }

    @Test
    fun profile_showsStatsAfterTheFirstWalk() {
        compose.setContent {
            DanskStiTheme { ProfileStatisticsSectionCard(stats = HikingStatisticsSummary(totalKmWalked = 12.4, hikingDaysCount = 1), locale = Locale("da", "DK")) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("profile_statistics_card").assertExists()
        compose.onNodeWithTag("profile_first_trip_card").assertDoesNotExist()
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performClickCompat() {
        this.performClick()
    }
}
