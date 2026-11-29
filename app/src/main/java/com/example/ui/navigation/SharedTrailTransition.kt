package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * Card-to-page transition for trails (UX batch 5): the trail card's image grows into the trail
 * page's header and the name moves into the title. MainActivity provides the scopes; without them
 * (previews, tests that compose a screen directly) the modifiers do nothing.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalNavAnimatedScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@Composable
fun ProvideNavAnimatedScope(scope: AnimatedVisibilityScope, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNavAnimatedScope provides scope, content = content)
}

object TrailSharedKeys {
    fun header(trailId: String) = "trail_header_$trailId"
    fun name(trailId: String) = "trail_name_$trailId"
}

/** Shares this element's bounds under [key] between Udforsk and the trail page. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.trailSharedBounds(key: String?): Modifier {
    if (key == null) return this
    val shared = LocalSharedTransitionScope.current ?: return this
    val anim = LocalNavAnimatedScope.current ?: return this
    return with(shared) {
        this@trailSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = anim,
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
        )
    }
}

/** The trail name, shared between the card and the page title. */
@Composable
fun Modifier.trailSharedBoundsName(trailId: String): Modifier = trailSharedBounds(TrailSharedKeys.name(trailId))
