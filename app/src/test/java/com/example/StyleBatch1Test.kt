package com.example

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.DarkColorScheme
import com.example.ui.theme.DarkDanskStiColors
import com.example.ui.theme.LightColorScheme
import com.example.ui.theme.LightDanskStiColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Style batch S1 – colour foundation. Plain JVM test (no Android needed). */
class StyleBatch1Test {

    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")

    private fun roles(s: ColorScheme): Map<String, Color> = mapOf(
        "primary" to s.primary, "onPrimary" to s.onPrimary, "primaryContainer" to s.primaryContainer,
        "onPrimaryContainer" to s.onPrimaryContainer, "inversePrimary" to s.inversePrimary,
        "secondary" to s.secondary, "onSecondary" to s.onSecondary, "secondaryContainer" to s.secondaryContainer,
        "onSecondaryContainer" to s.onSecondaryContainer, "tertiary" to s.tertiary, "onTertiary" to s.onTertiary,
        "tertiaryContainer" to s.tertiaryContainer, "onTertiaryContainer" to s.onTertiaryContainer,
        "background" to s.background, "onBackground" to s.onBackground, "surface" to s.surface,
        "onSurface" to s.onSurface, "surfaceVariant" to s.surfaceVariant, "onSurfaceVariant" to s.onSurfaceVariant,
        "surfaceTint" to s.surfaceTint, "inverseSurface" to s.inverseSurface, "inverseOnSurface" to s.inverseOnSurface,
        "error" to s.error, "onError" to s.onError, "errorContainer" to s.errorContainer,
        "onErrorContainer" to s.onErrorContainer, "outline" to s.outline, "outlineVariant" to s.outlineVariant,
        "surfaceBright" to s.surfaceBright, "surfaceDim" to s.surfaceDim,
        "surfaceContainerLowest" to s.surfaceContainerLowest, "surfaceContainerLow" to s.surfaceContainerLow,
        "surfaceContainer" to s.surfaceContainer, "surfaceContainerHigh" to s.surfaceContainerHigh,
        "surfaceContainerHighest" to s.surfaceContainerHighest
    )

    private fun contrast(a: Color, b: Color): Double {
        val l1 = a.luminance() + 0.05; val l2 = b.luminance() + 0.05
        return maxOf(l1, l2) / minOf(l1, l2)
    }

    @Test
    fun noRoleIsLeftAtMaterialsPurpleBaseline() {
        // scrim is black in both baselines and ours on purpose, so it isn't compared
        val baseLight = roles(lightColorScheme()); val baseDark = roles(darkColorScheme())
        // Pure white or black may match the baseline by design (e.g. onPrimary); every tinted role must not
        fun neutral(c: Color?) = c == Color.White || c == Color.Black
        roles(LightColorScheme).forEach { (name, c) -> if (!neutral(c)) assertNotEquals("light $name is Material's default", baseLight[name], c) }
        roles(DarkColorScheme).forEach { (name, c) -> if (!neutral(c)) assertNotEquals("dark $name is Material's default", baseDark[name], c) }
    }

    @Test
    fun keyPairsAreReadable() {
        for ((label, s) in listOf("light" to LightColorScheme, "dark" to DarkColorScheme)) {
            assertTrue("$label onPrimary", contrast(s.onPrimary, s.primary) >= 4.5)
            assertTrue("$label onSecondary", contrast(s.onSecondary, s.secondary) >= 4.5)
            assertTrue("$label onSurface on the highest container", contrast(s.onSurface, s.surfaceContainerHighest) >= 4.5)
            assertTrue("$label onSurfaceVariant", contrast(s.onSurfaceVariant, s.surface) >= 4.5)
            assertTrue("$label inverse (snackbars)", contrast(s.inverseOnSurface, s.inverseSurface) >= 4.5)
            assertTrue("$label onError", contrast(s.onError, s.error) >= 4.0)
        }
        for ((label, c) in listOf("light" to LightDanskStiColors, "dark" to DarkDanskStiColors)) {
            assertTrue("$label onWarning", contrast(c.onWarning, c.warning) >= 4.5)
            assertEquals("photo credit text is white in both themes", Color.White, c.onPhotoScrim)
        }
        // In dark mode the page and its cards are different steps of the ladder
        assertNotEquals(DarkColorScheme.background, DarkColorScheme.surface)
    }

    @Test
    fun amberMeansWarning_greenMeansSelected() {
        assertNotEquals(LightDanskStiColors.warning, LightColorScheme.secondary)
        val banners = ui.resolve("screens/NavigationCueAndOffRouteBanners.kt").readText()
        assertFalse(banners.contains("colorScheme.secondary"))
        assertTrue(banners.contains("DanskStiTheme.colors.warning"))
        val kort = ui.resolve("screens/KortScreen.kt").readText()
        assertTrue(kort.contains("if (isSelected) colorScheme.secondary else"))
    }

    @Test
    fun photoCreditsUseTheScrimTextColour() {
        for (f in listOf("screens/TrailCardImageHeader.kt", "screens/TrailDetailHero.kt")) {
            val src = ui.resolve(f).readText()
            assertTrue(f, src.contains("contentColor = com.example.ui.theme.DanskStiTheme.colors.onPhotoScrim"))
            assertFalse(f, src.contains("contentColor = MaterialTheme.colorScheme.surface"))
        }
    }

    @Test
    fun fadedOutlinesAndFillsUseNamedRoles() {
        val sources = ui.walkTopDown().filter { it.extension == "kt" && !it.path.contains("/theme/") }.map { it.readText() }.toList()
        val fadedOutline = Regex("""outline\.copy\(alpha = 0\.(?:[0-3][0-9]?|40?)f\)""")
        val fadedFill = Regex("""surfaceVariant\.copy\(alpha = [0-9.]+f\)""")
        assertEquals(0, sources.sumOf { fadedOutline.findAll(it).count() })
        assertEquals(0, sources.sumOf { fadedFill.findAll(it).count() })
    }
}
