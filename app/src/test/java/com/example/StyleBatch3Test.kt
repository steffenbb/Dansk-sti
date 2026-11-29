package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.NearestPoiCategory
import com.example.ui.components.StiBadge
import com.example.ui.components.StiChips
import com.example.ui.components.StiIcons
import com.example.ui.components.StiNotice
import com.example.ui.components.StiSegment
import com.example.ui.components.StiSegmentedControl
import com.example.ui.components.StiTone
import com.example.ui.theme.CardShape
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.PillShape
import com.example.ui.theme.Shapes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Style batch S3 – components, shapes and icons. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class StyleBatch3Test {

    @get:Rule
    val compose = createComposeRule()

    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val ui = main.resolve("java/com/example/ui")
    private val sources by lazy { ui.walkTopDown().filter { it.extension == "kt" && !it.path.contains("/theme/") }.associate { it.relativeTo(ui).path to it.readText() } }

    private fun calls(src: String, name: String): List<String> = Regex("""(?<![A-Za-z.])$name\(""").findAll(src).map { m ->
        var d = 0; var j = m.range.last
        while (j < src.length) { if (src[j] == '(') d++ else if (src[j] == ')') { d--; if (d == 0) break }; j++ }
        src.substring(m.range.last, j)
    }.toList()

    @Test
    fun shapeScale_pillsForChipsAndButtons_20dpCards() {
        assertEquals(PillShape, Shapes.small)
        assertEquals(CardShape, Shapes.medium)
        val literals = sources.values.sumOf { Regex("""RoundedCornerShape\((?:5|6|7|16|20|22|24)\.dp\)""").findAll(it).count() }
        assertEquals("hand-written radii now use tokens", 0, literals)
    }

    @Test
    fun buttonsArePills_inThreeSizes() {
        sources.filterKeys { !it.endsWith("PlannerSheetActionButtons.kt") }.forEach { (path, src) ->
            for (name in listOf("Button", "OutlinedButton", "TextButton", "FilledTonalButton")) {
                calls(src, name).forEach { span ->
                    assertFalse("$path $name sets a non-pill shape", Regex("""shape = (com\.example\.ui\.theme\.)?(TileShape|CardShape|ChipShape)""").containsMatchIn(span))
                    Regex("""heightIn\(min = ([0-9]+)\.dp""").find(span)?.let {
                        assertTrue("$path $name height ${it.groupValues[1]}", it.groupValues[1].toInt() in setOf(40, 48, 56))
                    }
                }
            }
        }
    }

    @Test
    fun everyFilterChipUsesTheSharedStyle() {
        var chips = 0
        sources.forEach { (path, src) ->
            calls(src, "FilterChip").forEach { span ->
                chips++
                assertTrue("$path chip border", span.contains("StiChips.border("))
            }
        }
        assertTrue(chips >= 15)
    }

    @Test
    fun segmentedControl_slidesAndSelects() {
        compose.setContent {
            var sel by remember { mutableIntStateOf(0) }
            DanskStiTheme {
                StiSegmentedControl(
                    segments = listOf(StiSegment("Liste", testTag = "a"), StiSegment("Kort", testTag = "b")),
                    selectedIndex = sel,
                    onSelect = { sel = it }
                )
            }
        }
        compose.onNodeWithTag("a").assertIsSelected()
        compose.onNodeWithTag("b").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("b").assertIsSelected()
        // Udforsk and the planner use the same control
        assertTrue(sources.getValue("screens/TrailBrowserScreen.kt").contains("StiSegmentedControl("))
        assertTrue(sources.getValue("screens/planner/RouteBuilderOverlays.kt").contains("StiSegmentedControl("))
    }

    @Test
    fun noticeAndBadge_render() {
        compose.setContent {
            DanskStiTheme {
                Column {
                    StiNotice(tone = StiTone.TIP, icon = StiIcons.weather("☀️"), text = "Et tip")
                    StiBadge(text = "Online rute", tone = StiTone.TIP)
                }
            }
        }
        compose.onNodeWithText("Et tip").assertExists()
        compose.onNodeWithText("Online rute").assertExists()
        assertTrue(sources.getValue("components/FirstTimeTip.kt").contains("StiNotice("))
    }

    @Test
    fun roundedIcons_noEmojiOnScreen() {
        sources.forEach { (path, src) ->
            assertFalse("$path uses filled icons", Regex("""Icons\.(Default|Filled|AutoMirrored\.Filled)\.""").containsMatchIn(src))
        }
        assertNotEquals(StiIcons.weather("☀️"), StiIcons.weather("⛈️"))
        NearestPoiCategory.values().forEach { StiIcons.nearestPoi(it) }
        val res = main.resolve("res")
        for (d in listOf("values", "values-en", "values-de")) {
            val xml = res.resolve("$d/strings.xml").readText()
            for (key in listOf("ui_routebuilderscreen_vand_138", "ui_plannerbottomsheet_mm_225", "smart_sunset_warning_fmt", "ui_navigationscreen_dansk_n_dkald_112_74")) {
                val v = Regex("""name="$key">([^<]*)<""").find(xml)!!.groupValues[1]
                assertFalse("$d $key has an emoji", v.codePoints().anyMatch { it in 0x1F300..0x1FAFF || it in 0x2600..0x27BF })
            }
        }
        // Underlined web-style links are gone
        assertFalse(sources.values.any { it.contains("TextDecoration.Underline") })
    }
}
