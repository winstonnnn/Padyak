package com.padyak.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.padyak.app.navigation.PadyakNavHost
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.feature.record.navigation.RECORD_ROUTE
import com.padyak.feature.safety.navigation.SOS_ROUTE

@Composable
fun PadyakApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // The bottom bar is only shown on the main tabs.
    // Safety opens the full-screen SOS screen, so it hides the bar too.
    val currentTab = BottomTab.entries.find { it.route == currentRoute }
    val showBottomBar = currentTab != null && currentTab != BottomTab.Safety

    Scaffold(
        containerColor = PadyakColors.Background,
        contentWindowInsets = WindowInsets(0), // each screen handles its own system bars
        bottomBar = {
            if (showBottomBar) {
                PadyakBottomBar(
                    currentTab = currentTab,
                    onTabClick = { tab -> navController.navigateToTab(tab) },
                    onRecordClick = { navController.navigate(RECORD_ROUTE) },
                )
            }
        },
    ) { innerPadding ->
        PadyakNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .then(if (showBottomBar) Modifier.statusBarsPadding() else Modifier),
        )
    }
}

/** Switch tabs without stacking screens, and keep each tab's scroll state. */
private fun NavHostController.navigateToTab(tab: BottomTab) {
    if (tab == BottomTab.Safety) {
        navigate(SOS_ROUTE)
        return
    }
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
