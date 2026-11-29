package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MapLayersState
import com.example.ui.components.MapAttributionPill
import com.example.ui.theme.bleedHorizontally
import com.example.ui.map.scaleBarOffsetAbove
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

/** Polish P2 – small phones, large text and the map chrome. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class PolishP2Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val ui: File = main.resolve("java/com/example/ui")

    @Test
    fun scaleBar_clearsTheBannerStack() {
        // Default maps: an attribution pill 8 dp up and 24 dp tall keeps the old 38 dp offset
        assertEquals(38f, scaleBarOffsetAbove(38f, 8f, 24f), 0.01f)
        // Kort offline: attribution 88 dp up, offline pill + info button ≈ 68 dp tall
        assertEquals(162f, scaleBarOffsetAbove(116f, 88f, 68f), 0.01f)
        // Nothing measured yet: the requested offset
        assertEquals(116f, scaleBarOffsetAbove(116f, 88f, 0f), 0.01f)
    }

    @Test
    fun bleed_runsTheChildToTheParentsEdges() {
        compose.setContent {
            Box(Modifier.width(300.dp)) {
                Column(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                    Box(Modifier.bleedHorizontally(16.dp).fillMaxWidth().height(10.dp).testTag("bled"))
                    Box(Modifier.fillMaxWidth().height(10.dp).testTag("plain"))
                }
            }
        }
        val bled = compose.onNodeWithTag("bled").getBoundsInRoot()
        val plain = compose.onNodeWithTag("plain").getBoundsInRoot()
        assertEquals(300f, (bled.right - bled.left).value, 0.5f)
        assertEquals(0f, bled.left.value, 0.5f)
        assertEquals(268f, (plain.right - plain.left).value, 0.5f)
    }

    @Test
    fun attributionButton_isAtLeast32dp() {
        compose.setContent { DanskStiTheme { MapAttributionPill(layersState = MapLayersState(), modifier = Modifier.testTag("pill")) } }
        val b = compose.onNodeWithTag("pill").getBoundsInRoot()
        assertTrue((b.bottom - b.top).value >= 32f)
        assertTrue((b.right - b.left).value >= 32f)
    }

    @Test
    fun kortTools_alwaysFit_withShortTranslatedLabels() {
        val kort = ui.resolve("screens/KortScreen.kt").readText()
        assertFalse("tools no longer scroll", kort.contains(".horizontalScroll("))
        assertFalse(kort.contains("kort_tool_row_scroll_indicator"))
        assertTrue(kort.contains("private fun RowScope.KortFloatingToolButton(") && kort.contains(".weight(1f)"))
        assertEquals(4, Regex("""description = stringResource\(R\.string\.map_tool_""").findAll(kort).count())
        for (dir in listOf("values", "values-en", "values-de")) {
            val xml = main.resolve("res/$dir/strings.xml").readText()
            for (k in listOf("map_tool_short_plan", "map_tool_short_save", "map_tool_short_measure", "map_tool_short_offline")) {
                assertTrue("$k in $dir", xml.contains("name=\"$k\""))
            }
        }
        assertEquals("Mål", app.getString(R.string.map_tool_short_measure))
    }

    @Test
    fun scrollingRows_fadeAndCarouselsBleed() {
        assertTrue(ui.resolve("screens/ExploreFilterRow.kt").readText().contains(".horizontalFadingEdges(filterScroll)"))
        val guide = ui.resolve("screens/HowToGuideScreen.kt").readText()
        assertTrue(guide.contains(".horizontalFadingEdges(chipScroll)"))
        assertFalse("guide chips are one row", guide.contains("FlowRow("))
        assertTrue(ui.resolve("screens/FeaturedTrailsRow.kt").readText().contains("Modifier.bleedHorizontally(Spacing.s4).fillMaxWidth()"))
        val explore = ui.resolve("screens/TrailBrowserScreen.kt").readText()
        assertTrue(explore.contains(".nestedScroll(searchCollapse)") && explore.contains("!isMapView && searchQuery.isEmpty()"))
    }
}
