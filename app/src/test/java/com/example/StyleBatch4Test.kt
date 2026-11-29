package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.ui.components.SkeletonLoadingList
import com.example.ui.components.switchThumbIcon
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.staggeredAppear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Style batch S4 – motion and feel. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class StyleBatch4Test {

    @get:Rule
    val compose = createComposeRule()

    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")
    private fun src(p: String) = ui.resolve(p).readText()

    @Test
    fun listsArrive_onlyOnTheFirstScreen() {
        compose.setContent {
            DanskStiTheme {
                Column {
                    repeat(10) { i -> Text("rad $i", modifier = Modifier.staggeredAppear(i).testTag("row_$i")) }
                }
            }
        }
        compose.waitForIdle()
        (0 until 10).forEach { compose.onNodeWithTag("row_$it").assertExists() }
        assertEquals(2, Regex("""staggeredAppear\(trails\.indexOf\(trail\)\)""").findAll(src("screens/TrailBrowserListAndMapContent.kt")).count())
        assertEquals(6, Regex("""staggeredAppear\(""").findAll(src("screens/SavedPlansScreen.kt")).count())
        assertTrue(src("screens/FeaturedTrailsRow.kt").contains(".staggeredAppear(index)"))
    }

    @Test
    fun switchesShowACheck_andEverySwitchTicks() {
        var on: Any? = null; var off: Any? = Unit
        compose.setContent { on = switchThumbIcon(true); off = switchThumbIcon(false) }
        compose.waitForIdle()
        assertNotNull(on)
        assertNull(off)
        val all = ui.walkTopDown().filter { it.extension == "kt" }.map { it.readText() }.joinToString("\n")
        val switches = Regex("""(?<![A-Za-z.])Switch\(\s*\n""").findAll(all).count()
        val thumbs = Regex("""thumbContent = com\.example\.ui\.components\.switchThumbIcon\(""").findAll(all).count()
        assertTrue(switches >= 10)
        assertEquals("every switch has the check thumb", switches, thumbs)
    }

    @Test
    fun skeletonShimmers_insteadOfPulsing() {
        compose.setContent { DanskStiTheme { SkeletonLoadingList(itemCount = 2) } }
        compose.onNodeWithTag("skeleton_loading_list").assertExists()
        val common = src("components/CommonComponents.kt")
        assertTrue(common.contains("skeleton_shimmer"))
        assertFalse(common.contains("skeleton_alpha"))
    }

    @Test
    fun pressFeedback_parallax_tabPop_countingDays() {
        val all = ui.walkTopDown().filter { it.extension == "kt" }.map { it.readText() }.joinToString("\n")
        assertTrue("cards spring when pressed", Regex("""springClickable\(pressedScale = 0\.98f""").findAll(all).count() >= 10)
        assertTrue(src("screens/TrailDetailHero.kt").contains("collapseFraction"))
        assertTrue(src("screens/TrailDetailScreen.kt").contains("TrailHeroImage(hero, collapseFraction ="))
        assertEquals(2, Regex("""bookmarkPop\(isSelected\)""").findAll(src("navigation/DanskStiBottomBar.kt")).count())
        assertTrue(src("screens/TrailDetailContentSection.kt").contains("countUp(estimatedDays)"))
    }
}
