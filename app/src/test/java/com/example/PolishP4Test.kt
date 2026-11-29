package com.example

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.NavigationMapMode
import com.example.ui.screens.CreditGroup
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.computeOffRouteDirectionOrArrow
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.stiHeading
import com.example.ui.viewmodel.RouteBuilderViewModel
import com.example.ui.viewmodel.plannerDuration
import com.example.ui.viewmodel.plannerKm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Polish P4 – accessibility, language and one clear download setting. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class PolishP4Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val ui: File = main.resolve("java/com/example/ui")
    private fun src(path: String) = ui.resolve(path).readText()
    private fun strings(dir: String) = main.resolve("res/$dir/strings.xml").readText()

    @Test
    fun plannerNames_andDurations_comeFromResources() {
        val vm = RouteBuilderViewModel(app)
        assertEquals("ca. 2 t 15 min", vm.plannerDuration(135))
        assertEquals("ca. 40 min", vm.plannerDuration(40))
        assertEquals("12,3", vm.plannerKm(12.34))
        for (f in listOf("viewmodel/RouteBuilderViewModel.kt", "viewmodel/RouteBuilderViewModelDays.kt", "viewmodel/RouteBuilderViewModelEditing.kt", "viewmodel/RouteBuilderViewModelLegs.kt", "viewmodel/RouteBuilderViewModelSearchAndSheet.kt")) {
            val s = src(f)
            for (literal in listOf("\"Overnatning\"", "\"Etapeslut Dag", "\"Omvejspunkt\"", "\"Start (km", "\"Slut (km", "\"Punkt (km", "\"ca. \$", "\"kl. ")) {
                assertFalse("$literal in $f", s.contains(literal))
            }
        }
        assertEquals("Etapeslut Dag 2 (km 14,5)", app.getString(R.string.wp_name_stage_end_day_km_fmt, 2, "14,5"))
    }

    @Test
    fun visibleTexts_haveNoHardCodedDanish() {
        assertFalse(src("screens/SavedPlansScreen.kt").contains("\"Henter offline data..."))
        for (f in listOf("screens/OfflineBRouterSection.kt", "screens/SavedPlansDialogs.kt")) assertFalse(f, src(f).contains("\"Henter rutedata..."))
        val nav = src("screens/NavigationStatsAndDrawer.kt")
        assertFalse(nav.contains("?: \"Overnatning\"") || nav.contains("?: \"Indkøb\""))
        assertFalse(src("components/MarkedRouteDetailSheet.kt").contains("\"Kunne ikke gemme rute. \""))
        assertTrue(src("screens/ExploreFilterRow.kt").contains("R.string.explore_overnight_all"))
    }

    @Test
    fun compassDirection_isDanishByDefault() {
        val (_, text) = computeOffRouteDirectionOrArrow(45f, null, NavigationMapMode.FOLLOW_NORTH_UP)
        assertEquals("mod NØ", text)
        val (_, west) = computeOffRouteDirectionOrArrow(270f, null, NavigationMapMode.FOLLOW_NORTH_UP)
        assertEquals("mod V", west)
        assertTrue(strings("values-en").contains("<string name=\"compass_points_csv\">N,NE,E,SE,S,SW,W,NW</string>"))
    }

    @Test
    fun oneWifiSetting_forMapsAndRouteData() {
        assertEquals("Store downloads kun via Wi-Fi", app.getString(R.string.downloads_wifi_only))
        for (f in listOf("screens/OfflineBRouterSection.kt", "screens/ProfileComponentsAndPrivacy.kt", "screens/OfflineTrailsScreen.kt", "screens/SavedPlansDialogs.kt")) {
            assertTrue(f, src(f).contains("R.string.downloads_wifi_only"))
        }
        assertFalse(strings("values").contains("name=\"storage_wifi_only_downloads\""))
        assertFalse(strings("values").contains("name=\"offline_wifi_only_map_tiles\""))
        val offline = src("viewmodel/OfflineViewModel.kt")
        assertTrue(offline.contains("fun setBRouterWifiOnly(wifiOnly: Boolean) = setMapTilesWifiOnly(wifiOnly)"))
        assertTrue(offline.contains("settingsRepository.offlineDownloadsWifiOnlyFlow.collect"))
        assertTrue(src("viewmodel/SavedViewModel.kt").contains("downloadSettings.setOfflineDownloadsWifiOnly(enabled)"))
    }

    @Test
    fun privacyPage_leadsWithPurpose_andKeepsHosts() {
        compose.setContent { DanskStiTheme { PrivacyScreen(onBack = {}) } }
        compose.onNodeWithTag("privacy_screen_list").performScrollToNode(hasText("Ruteberegning"))
        compose.onNodeWithText("Ruteberegning").assertExists()
        compose.onNodeWithText("brouter.de").assertExists()
        // Section titles are headings for TalkBack
        compose.onNodeWithText(app.getString(R.string.privacy_no_tracking_headline)).assertExists()
    }

    @Test
    fun headings_guideButton_andCreditGroups() {
        val headingFiles = listOf("screens/TrailBrowserScreen.kt", "screens/SavedPlansScreen.kt", "screens/ProfileScreen.kt", "screens/TrailDetailContentSection.kt", "screens/FeaturedTrailsRow.kt", "screens/LibraryHeaderCards.kt", "screens/TrailDetailPlacesSections.kt", "screens/DataCreditsScreen.kt")
        for (f in headingFiles) assertTrue(f, src(f).contains(".stiHeading()"))
        assertTrue(src("screens/HowToGuideScreen.kt").contains("if (isFirstLaunchOnboarding) R.string.how_to_guide_got_it_btn else R.string.btn_close"))
        assertEquals(5, CreditGroup.values().size)
        assertEquals(14, Regex("""group = CreditGroup\.""").findAll(src("screens/DataCreditsScreen.kt")).count())
        for (dir in listOf("values-en", "values-de")) {
            val xml = strings(dir)
            for (k in listOf("credit_group_maps", "privacy_service_brouter_purpose", "downloads_wifi_only", "wp_name_overnight", "planner_time_estimate_h_m_fmt", "brouter_downloading_generic", "compass_points_csv")) {
                assertTrue("$k in $dir", xml.contains("name=\"$k\""))
            }
        }
    }

    @Test
    fun headingSemantics_areSet() {
        compose.setContent {
            DanskStiTheme {
                androidx.compose.material3.Text("Udvalgte ruter", modifier = androidx.compose.ui.Modifier.stiHeading())
            }
        }
        compose.onNodeWithText("Udvalgte ruter").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }
}
