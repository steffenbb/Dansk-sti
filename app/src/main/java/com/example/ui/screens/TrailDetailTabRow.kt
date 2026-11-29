package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * The trail page's tabs (Oversigt, Overnatning, Vand & mad, Vejr, Transport). An edge fade on the
 * right shows that the row scrolls, so "Transport" isn't missed on narrow phones (UX batch 5).
 */
@Composable
fun TrailDetailTabRow(selectedTabIndex: Int, onSelectTab: (Int) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        stringResource(R.string.trail_detail_tab_overview),
        stringResource(R.string.trail_detail_tab_overnight),
        stringResource(R.string.trail_detail_tab_water_food),
        stringResource(R.string.trail_detail_tab_weather),
        stringResource(R.string.trail_detail_tab_transport)
    )
    val tabTags = listOf("tab_oversigt", "tab_overnatning", "tab_vand_&_mad", "tab_vejr", "tab_transport")
    val surface = MaterialTheme.colorScheme.surface
    Box(modifier = modifier) {
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { onSelectTab(index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTabIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.testTag(tabTags.getOrElse(index) { "tab_$index" })
                )
            }
        }
        // matchParentSize: the tab row is a SubcomposeLayout, so no intrinsic sizing here
        Box(
            modifier = Modifier
                .matchParentSize()
                .wrapContentWidth(Alignment.End)
                .width(28.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, surface)))
                .testTag("trail_detail_tabs_edge_fade")
        )
    }
}
