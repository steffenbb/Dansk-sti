package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.OfflineMapsEmptyCard
import com.example.ui.screens.heroTopShadeAlpha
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

/** Polish P5 – finishing touches. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class PolishP5Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val ui: File = main.resolve("java/com/example/ui")
    private fun src(path: String) = ui.resolve(path).readText()

    @Test
    fun offlineEmptyCard_isCompact_andLeadsToExplore() {
        var explored = 0
        compose.setContent { DanskStiTheme { OfflineMapsEmptyCard(onExploreTrails = { explored++ }) } }
        compose.onNodeWithText("Ingen kort er hentet endnu", substring = true).assertExists()
        compose.onNodeWithTag("empty_offline_action_button").performClick()
        assertEquals(1, explored)
    }

    @Test
    fun offlineTab_hasTwoSections_mapsFirst() {
        val saved = src("screens/SavedPlansScreen.kt")
        val maps = saved.indexOf("item(key = \"offline_maps_header\")")
        val routeData = saved.indexOf("item(key = \"route_data_header\")")
        val brouter = saved.indexOf("item(key = \"brouter_denmark_card\")")
        assertTrue(maps in 0 until routeData && routeData < brouter)
        assertFalse("no full-height empty state under the route data", saved.contains("R.string.library_empty_offline)"))
        assertEquals("Offline-kort", app.getString(R.string.library_offline_maps_header))
    }

    @Test
    fun kortTip_showsTheLayersIcon_withShorterCopy() {
        assertTrue(src("screens/KortScreen.kt").contains("icon = Icons.Rounded.Layers,"))
        assertTrue(src("components/FirstTimeTip.kt").contains("icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Outlined.Lightbulb"))
        assertTrue(app.getString(R.string.tip_kort_layers).length < 60)
    }

    @Test
    fun heroTopShade_isLighterInDarkMode() {
        assertEquals(0.35f, heroTopShadeAlpha(isDark = false), 0f)
        assertEquals(0.25f, heroTopShadeAlpha(isDark = true), 0f)
    }

    @Test
    fun newStrings_areTranslated() {
        for (dir in listOf("values-en", "values-de")) {
            val xml = main.resolve("res/$dir/strings.xml").readText()
            for (k in listOf("library_offline_maps_header", "library_route_data_header", "library_empty_offline_compact")) {
                assertTrue("$k in $dir", xml.contains("name=\"$k\""))
            }
        }
    }
}
