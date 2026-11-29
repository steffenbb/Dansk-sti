package com.example.ui.navigation

import com.example.ui.theme.bookmarkPop
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.TabularBodyStyle
import java.util.Locale

data class ActiveTripBannerState(
    val isActive: Boolean = false,
    val currentDay: Int = 1,
    val remainingKm: Double = 0.0,
    val destinationName: String = "",
    val planId: Long? = null
)

data class BottomBarTabItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val MainBottomBarTabs = listOf(
    BottomBarTabItem(
        route = Screen.Explore.route,
        labelResId = R.string.nav_explore,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore_tab"
    ),
    BottomBarTabItem(
        route = Screen.Map.route,
        labelResId = R.string.nav_map,
        selectedIcon = Icons.Rounded.Map,
        unselectedIcon = Icons.Outlined.Map,
        testTag = "nav_map_tab"
    ),
    BottomBarTabItem(
        route = Screen.Saved.route,
        labelResId = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved_tab"
    ),
    BottomBarTabItem(
        route = Screen.Profile.route,
        labelResId = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile_tab"
    )
)

@Composable
fun DanskStiBottomBar(
    currentRoute: String?,
    activeTripState: ActiveTripBannerState = ActiveTripBannerState(),
    onContinueActiveTrip: () -> Unit = {},
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = com.example.ui.components.rememberHaptics()
    Column(modifier = modifier.fillMaxWidth()) {
        // Slides in when a trip starts and out when it ends (UI audit batch 2)
        androidx.compose.animation.AnimatedVisibility(
            visible = activeTripState.isActive,
            enter = com.example.ui.theme.Motion.ExpandEnter,
            exit = com.example.ui.theme.Motion.ExpandExit
        ) {
            ActiveTripSlimBanner(
                state = activeTripState,
                onClick = onContinueActiveTrip
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dansk_sti_bottom_bar")
        ) {
            MainBottomBarTabs.forEach { tab ->
                val isSelected = currentRoute == tab.route
                val tabLabel = stringResource(tab.labelResId)
                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (currentRoute != tab.route) {
                            haptics(com.example.ui.components.HapticKind.TICK, "tab_${tab.route}")
                            onNavigate(tab.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tabLabel,
                            // Style batch S4: the newly selected tab's icon pops
                            modifier = Modifier.bookmarkPop(isSelected)
                        )
                    },
                    label = {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(tab.testTag)
                )
            }
        }
    }
}

@Composable
fun DanskStiNavigationRail(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val railHaptics = com.example.ui.components.rememberHaptics()
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 72.dp, max = 96.dp)
                .statusBarsPadding()
                .testTag("dansk_sti_navigation_rail")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MainBottomBarTabs.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    val tabLabel = stringResource(tab.labelResId)
                    NavigationRailItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != tab.route) {
                                railHaptics(com.example.ui.components.HapticKind.TICK, "tab_${tab.route}")
                                onNavigate(tab.route)
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tabLabel,
                                // Style batch S4: the newly selected tab's icon pops
                                modifier = Modifier.bookmarkPop(isSelected)
                            )
                        },
                        label = {
                            Text(
                                text = tabLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
        VerticalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
fun ActiveTripSlimBanner(
    state: ActiveTripBannerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kmFormatted = String.format(Locale.GERMAN, "%.1f", state.remainingKm)
    val bannerText = stringResource(
        R.string.active_trip_format,
        state.currentDay,
        kmFormatted,
        state.destinationName
    )
    val contentDesc = stringResource(
        R.string.active_trip_bar_cd,
        state.currentDay,
        kmFormatted,
        state.destinationName
    )

    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDesc }
            .testTag("active_trip_slim_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                LiveDot()
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = bannerText,
                    style = TabularBodyStyle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * UI audit batch 4: a softly pulsing "live" dot while a trip is active (1.6 s). Stays still when the
 * system's animations are off. Decorative: the banner text already says a trip is running.
 */
@Composable
private fun LiveDot() {
    val color = com.example.ui.theme.DanskStiTheme.colors.success
    val animate = com.example.ui.theme.rememberAnimationsEnabled()
    val alpha = if (animate) {
        val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "live_dot")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                androidx.compose.animation.core.tween(800, easing = com.example.ui.theme.Motion.Standard),
                androidx.compose.animation.core.RepeatMode.Reverse
            ),
            label = "live_dot_alpha"
        ).value
    } else 1f
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(8.dp)
            .graphicsLayer { this.alpha = alpha }
            .background(color, androidx.compose.foundation.shape.CircleShape)
            .testTag("active_trip_live_dot")
    )
}
