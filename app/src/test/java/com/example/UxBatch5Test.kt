package com.example

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HikingSettingsRanges
import com.example.ui.screens.CollapsingHeaderConnection
import com.example.ui.screens.ProfileDataSection
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileStartTimeChips
import com.example.ui.screens.TrailDetailTabRow
import com.example.ui.theme.DanskStiTheme
import com.example.ui.viewmodel.ExploreViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** UX batch 5 – modern polish. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class UxBatch5Test {

    @get:Rule
    val compose = createComposeRule()

    private val app: DanskStiApp get() = ApplicationProvider.getApplicationContext()
    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }

    @Test
    fun predictiveBack_isEnabled() {
        assertTrue(main.resolve("AndroidManifest.xml").readText().contains("android:enableOnBackInvokedCallback=\"true\""))
    }

    @Test
    fun trailHeader_collapsesOnScrollUp_andExpandsWhenPulledDown() {
        var h = 400f
        val c = CollapsingHeaderConnection(minPx = { 120f }, maxPx = { 400f }, height = { h }, setHeight = { h = it })
        // Scrolling up 100 px: the header takes all of it
        assertEquals(Offset(0f, -100f), c.onPreScroll(Offset(0f, -100f), NestedScrollSource.UserInput))
        assertEquals(300f, h, 0f)
        // Past the minimum it only takes what's left; the list gets the rest
        assertEquals(Offset(0f, -180f), c.onPreScroll(Offset(0f, -500f), NestedScrollSource.UserInput))
        assertEquals(120f, h, 0f)
        // Scrolling down is left to the list first
        assertEquals(Offset.Zero, c.onPreScroll(Offset(0f, 50f), NestedScrollSource.UserInput))
        // Leftover pull at the top of the list grows the header back
        assertEquals(Offset(0f, 80f), c.onPostScroll(Offset.Zero, Offset(0f, 80f), NestedScrollSource.UserInput))
        assertEquals(200f, h, 0f)

        val screen = main.resolve("java/com/example/ui/screens/TrailDetailScreen.kt").readText()
        assertTrue(screen.contains(".nestedScroll(headerCollapse)"))
        assertTrue(screen.contains("showStandardButtons = headerHasRoomForButtons"))
        assertTrue(screen.contains("TrailHeroToggleChip("))
    }

    @Test
    fun trailTabs_showTheyScroll_andTheOfflineLinkFoldsIntoTheButton() {
        compose.setContent { DanskStiTheme { TrailDetailTabRow(selectedTabIndex = 0, onSelectTab = {}) } }
        compose.onNodeWithTag("tab_transport").assertExists()
        compose.onNodeWithTag("trail_detail_tabs_edge_fade").assertExists()
        val content = main.resolve("java/com/example/ui/screens/TrailDetailContentSection.kt").readText()
        assertTrue(content.contains("if (downloadedTrail != null && !isOfflineMapDownloading) onDownloadOffline(trailId)"))
        assertTrue(content.contains("if (downloadedTrail == null) Row("))
    }

    @Test
    fun cardToPageTransition_isWired() {
        val activity = main.resolve("java/com/example/MainActivity.kt").readText()
        assertTrue(activity.contains("SharedTransitionLayout"))
        assertEquals(2, Regex("""ProvideNavAnimatedScope\(this\)""").findAll(activity).count())
        assertTrue(main.resolve("java/com/example/ui/screens/TrailBrowserCards.kt").readText().contains("TrailSharedKeys.header(trail.id)"))
        assertTrue(main.resolve("java/com/example/ui/screens/TrailDetailScreen.kt").readText().contains("TrailSharedKeys.header(trailId)"))
    }

    @Test
    fun pullToRefresh_finishes() {
        // Own store, cleared at the end, so the view model's work doesn't leak into later tests
        val store = androidx.lifecycle.ViewModelStore()
        val vm = androidx.lifecycle.ViewModelProvider(store, androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app))[ExploreViewModel::class.java]
        try {
        vm.refreshFromPull()
        // No composition here: drive the main looper the view model runs on
        val deadline = System.currentTimeMillis() + 60_000
        while (vm.isRefreshing.value && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(50)
        }
        assertFalse(vm.isRefreshing.value)
        assertTrue(main.resolve("java/com/example/ui/screens/TrailBrowserScreen.kt").readText().contains("PullToRefreshBox("))
        } finally {
            store.clear()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
        }
    }

    @Test
    fun startTime_chipsAndOther() {
        var chosen = "09:00"
        val other = HikingSettingsRanges.START_TIME_OPTIONS.first { it !in listOf("07:00", "08:00", "09:00", "10:00") }
        compose.setContent { DanskStiTheme { ProfileStartTimeChips(startTime = chosen, onSetStartTime = { chosen = it }) } }
        compose.onNodeWithTag("profile_start_time_chip_08:00").performClick()
        assertEquals("08:00", chosen)
        compose.onNodeWithText("Andet…").performClick()
        compose.onNodeWithTag("profile_start_time_option_$other").performClick()
        assertEquals(other, chosen)
        assertFalse(main.resolve("java/com/example/ui/screens/ProfileScreen.kt").readText().contains("profile_start_time_slider"))
    }

    @Test
    fun dataSection_isFoldedUntilOpened() {
        compose.setContent {
            DanskStiTheme { ProfileDataSection(offlineCount = 3, totalMb = 412.0) { Text("indhold", modifier = Modifier.testTag("data_content")) } }
        }
        compose.onNodeWithText("3 ruter offline · 412 MB").assertExists()
        compose.onNodeWithTag("data_content").assertDoesNotExist()
        compose.onNodeWithTag("profile_data_section_row").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("data_content").assertExists()
    }

    @Test
    fun profile_settingsAreGroupedByWhenTheyAreUsed() {
        compose.setContent { DanskStiTheme { ProfileScreen(onOpenCredits = {}) } }
        compose.onNodeWithText("Min vandring").assertExists()
        compose.onNodeWithTag("profile_screen_list").performScrollToNode(hasTestTag("profile_rain_alert_switch"))
        compose.onNodeWithText("Under turen").assertExists()
    }
}
