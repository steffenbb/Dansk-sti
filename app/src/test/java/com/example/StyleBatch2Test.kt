package com.example

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.example.ui.theme.Figtree
import com.example.ui.theme.TABULAR_FIGURES_FEATURE
import com.example.ui.theme.TabularLabelStyle
import com.example.ui.theme.TabularStatsTextStyle
import com.example.ui.theme.Typography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Style batch S2 – type. */
class StyleBatch2Test {

    private val main: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }

    private val roles get() = with(Typography) {
        listOf(displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall,
            titleLarge, titleMedium, titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, labelSmall)
    }

    @Test
    fun everyRoleUsesTheBundledTypeface_withARealScale() {
        roles.forEach { assertEquals(Figtree, it.fontFamily) }
        val sizes = roles.map { it.fontSize.value }
        // Sizes step down through the scale; the old theme had only four sizes
        assertTrue("at least 10 distinct sizes", sizes.toSet().size >= 10)
        assertTrue("nothing smaller than 12 sp", sizes.all { it >= 12f })
        assertEquals(32f, Typography.displayLarge.fontSize.value)
        assertEquals(20f, Typography.titleLarge.fontSize.value)
        assertTrue(Typography.titleLarge.fontSize.value > Typography.titleMedium.fontSize.value)
        assertTrue(Typography.bodyLarge.fontSize.value > Typography.bodySmall.fontSize.value)
        assertTrue(Typography.labelLarge.fontSize.value > Typography.labelSmall.fontSize.value)
        assertEquals(FontWeight.Normal, Typography.bodySmall.fontWeight)
    }

    @Test
    fun tabularFiguresOnlyOnNumberStyles() {
        roles.forEach { assertNull(it.fontFeatureSettings) }
        assertEquals(TABULAR_FIGURES_FEATURE, TabularStatsTextStyle.fontFeatureSettings)
        assertEquals(TABULAR_FIGURES_FEATURE, TabularLabelStyle.fontFeatureSettings)
    }

    @Test
    fun fontFilesAndLicenceShipWithTheApp() {
        for (w in listOf("regular", "medium", "semibold", "bold", "extrabold")) {
            assertTrue(w, main.resolve("res/font/figtree_$w.ttf").length() > 20_000)
        }
        assertTrue(main.resolve("assets/licenses/figtree_OFL.txt").readText().contains("SIL Open Font License"))
        assertTrue(main.resolve("java/com/example/ui/screens/DataCreditsScreen.kt").readText().contains("title = \"Figtree\""))
    }

    @Test
    fun smallTextIsNotBold_andHeadersHaveOneStyle() {
        val ui = main.resolve("java/com/example/ui")
        val src = ui.walkTopDown().filter { it.extension == "kt" && !it.path.contains("/theme/") }.map { it.readText() }.joinToString("\n")
        assertFalse(src.contains("FontWeight.Black"))
        assertFalse(src.contains("FontWeight.ExtraBold"))
        val list = ui.resolve("screens/TrailBrowserListAndMapContent.kt").readText()
        assertFalse("Udforsk section headers use titleLarge", Regex("""explore_section_[a-z_]+\),\s*\n\s*style = MaterialTheme\.typography\.titleMedium""").containsMatchIn(list))
    }
}
