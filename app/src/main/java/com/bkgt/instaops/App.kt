package com.bkgt.instaops

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

private data class Tab(val label: String, val icon: ImageVector)

@Composable
fun App() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        Tab("Today", Icons.Default.Today),
        Tab("Reels", Icons.Default.VideoLibrary),
        Tab("Trends", Icons.Default.Whatshot),
        Tab("Stats", Icons.Default.BarChart),
        Tab("More", Icons.Default.Tune),
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Pal.Bg)
            .systemBarsPadding()
            .imePadding()
    ) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> TodayScreen()
                1 -> ReelsScreen()
                2 -> TrendsScreen()
                3 -> StatsScreen()
                else -> MoreScreen()
            }
        }
        NavigationBar(containerColor = Pal.Card) {
            tabs.forEachIndexed { i, t ->
                NavigationBarItem(
                    selected = tab == i,
                    onClick = { tab = i },
                    icon = { Icon(t.icon, contentDescription = t.label) },
                    label = { Text(t.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Pal.Accent,
                        selectedTextColor = Pal.Accent,
                        unselectedIconColor = Pal.Muted,
                        unselectedTextColor = Pal.Muted,
                        indicatorColor = Pal.Bg,
                    )
                )
            }
        }
    }
}
