package com.example

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Route
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LandscapeIllustration
import com.example.ui.screens.WelcomeFlowScreen
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.DarkDanskStiColors
import com.example.ui.theme.LightDanskStiColors
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Style batch S5 – inviting touches. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class, qualifiers = "da")
class StyleBatch5Test {

    @get:Rule
    val compose = createComposeRule()

    private val ui: File = listOf(File("src/main"), File("app/src/main")).first { it.exists() }.resolve("java/com/example/ui")
    private fun src(p: String) = ui.resolve(p).readText()

    @Test
    fun illustration_drawsInBothThemes() {
        compose.setContent { DanskStiTheme(darkTheme = true) { LandscapeIllustration(modifier = Modifier.size(300.dp, 160.dp)) } }
        compose.waitForIdle()
        compose.onNodeWithTag("landscape_illustration").assertExists()
        assertNotEquals("the highlight follows the theme", LightDanskStiColors.highlight, DarkDanskStiColors.highlight)
    }

    @Test
    fun welcome_opensWithTheIllustration() {
        compose.setContent {
            DanskStiTheme { WelcomeFlowScreen(initialDailyTargetKm = 15.0, initialOvernight = emptySet(), onFinish = { _, _ -> }) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("landscape_illustration").assertExists()
        compose.onNodeWithText("Velkommen til Dansk Sti").assertExists()
    }

    @Test
    fun emptyStates_canBeIllustrated() {
        compose.setContent {
            DanskStiTheme {
                EmptyStateView(icon = Icons.Rounded.Route, sentence = "Tomt", actionLabel = "Gør noget", onAction = {}, illustrated = true)
            }
        }
        compose.onNodeWithTag("landscape_illustration").assertExists()
        assertTrue(src("screens/SavedPlansScreen.kt").contains("illustrated = true"))
        assertTrue(src("screens/TrailBrowserScreen.kt").contains("illustrated = true"))
    }

    @Test
    fun photos_getSoftScrims_andMapButtonsShareTheGlassLook() {
        for (f in listOf("screens/TrailCardImageHeader.kt", "screens/TrailDetailHero.kt")) {
            val s = src(f)
            assertTrue(f, s.contains("Brush.verticalGradient"))
            assertFalse("$f no grey credit box", s.contains("RoundedCornerShape(topEnd = 8.dp)"))
        }
        val planner = src("screens/RouteBuilderScreen.kt")
        assertTrue(Regex("""containerColor = MaterialTheme\.colorScheme\.surface\.copy\(alpha = com\.example\.ui\.theme\.Alpha\.Glass\)""").findAll(planner).count() >= 2)
        val crosshair = src("screens/planner/RouteBuilderSelectionAndCoachOverlays.kt")
        assertFalse(crosshair.contains("color = MaterialTheme.colorScheme.primaryContainer,\n                tonalElevation = 6.dp"))
    }
}

