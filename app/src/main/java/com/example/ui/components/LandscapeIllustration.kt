package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.DanskStiTheme
import com.example.ui.theme.Motion
import com.example.ui.theme.rememberAnimationsEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Style batch S5: the app's illustration – a Danish landscape in the brand palette (sky, sun,
 * rolling hills, a fjord, a marked path and a small shelter). Drawn, not a picture, so it follows
 * the theme in light and dark. On first display the layers rise in at different speeds (one
 * orchestrated moment); with animations off it is simply there.
 */
@Composable
fun LandscapeIllustration(modifier: Modifier = Modifier, animateIn: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val highlight = DanskStiTheme.colors.highlight
    // The nearest hill is the darkest layer in both themes (depth reads the same at night)
    val nearHill = if (DanskStiTheme.isDark) scheme.primaryContainer else scheme.secondary
    val animate = animateIn && rememberAnimationsEnabled()
    val layers = remember { List(4) { Animatable(if (animate) 0f else 1f) } }
    LaunchedEffect(animate) {
        if (animate) layers.forEachIndexed { i, a ->
            launch {
                delay(90L * i)
                a.animateTo(1f, Motion.data())
            }
        }
    }
    Canvas(modifier = modifier.testTag("landscape_illustration")) {
        val w = size.width
        val h = size.height
        // Sky
        drawRect(Brush.verticalGradient(listOf(scheme.primaryContainer, scheme.surface)))
        // Sun
        val sunRise = (1f - layers[0].value) * h * 0.25f
        drawCircle(highlight.copy(alpha = 0.9f), radius = w * 0.075f, center = Offset(w * 0.78f, h * 0.3f + sunRise))
        // Far, mid and near hills rise in with parallax (far moves least)
        hill(layers[1].value, h * 0.10f, scheme.primary.copy(alpha = 0.28f)) { p ->
            p.moveTo(0f, h * 0.55f)
            p.quadraticTo(w * 0.2f, h * 0.38f, w * 0.45f, h * 0.5f)
            p.quadraticTo(w * 0.7f, h * 0.62f, w, h * 0.42f)
        }
        // Fjord
        translate(top = (1f - layers[2].value) * h * 0.14f) {
            val fjord = Path().apply {
                moveTo(0f, h * 0.7f)
                quadraticTo(w * 0.3f, h * 0.62f, w * 0.62f, h * 0.7f)
                lineTo(w * 0.62f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(fjord, scheme.tertiary.copy(alpha = 0.55f))
        }
        hill(layers[2].value, h * 0.16f, scheme.primary.copy(alpha = 0.7f)) { p ->
            p.moveTo(w * 0.35f, h)
            p.quadraticTo(w * 0.55f, h * 0.52f, w * 0.8f, h * 0.6f)
            p.quadraticTo(w * 0.92f, h * 0.64f, w, h * 0.58f)
        }
        // Shelter on the mid hill
        translate(top = (1f - layers[2].value) * h * 0.16f) {
            val roof = Path().apply {
                moveTo(w * 0.7f, h * 0.6f)
                lineTo(w * 0.74f, h * 0.5f)
                lineTo(w * 0.78f, h * 0.6f)
                close()
            }
            drawPath(roof, scheme.secondary)
        }
        hill(layers[3].value, h * 0.22f, nearHill) { p ->
            p.moveTo(0f, h * 0.84f)
            p.quadraticTo(w * 0.25f, h * 0.72f, w * 0.5f, h * 0.86f)
            p.quadraticTo(w * 0.75f, h * 0.98f, w, h * 0.8f)
        }
        // The marked path winding over the near hill
        translate(top = (1f - layers[3].value) * h * 0.22f) {
            val trail = Path().apply {
                moveTo(w * 0.12f, h)
                cubicTo(w * 0.3f, h * 0.86f, w * 0.42f, h * 0.98f, w * 0.6f, h * 0.88f)
            }
            drawPath(
                trail, highlight,
                style = Stroke(width = h * 0.022f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(h * 0.05f, h * 0.04f)))
            )
        }
    }
}

/** A hill filled to the bottom edge; [progress] 0→1 raises it from [rise] below into place. */
private fun DrawScope.hill(progress: Float, rise: Float, color: androidx.compose.ui.graphics.Color, outline: (Path) -> Unit) {
    translate(top = (1f - progress) * rise) {
        val p = Path()
        outline(p)
        p.lineTo(size.width, size.height)
        p.lineTo(0f, size.height)
        p.close()
        drawPath(p, color)
    }
}
