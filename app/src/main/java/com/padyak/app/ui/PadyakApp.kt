package com.padyak.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.padyak.app.MainViewModel
import com.padyak.app.navigation.PadyakNavHost
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.feature.auth.AuthRoute
import com.padyak.feature.record.navigation.RECORD_ROUTE
import com.padyak.feature.safety.navigation.SOS_ROUTE

@Composable
fun PadyakApp(viewModel: MainViewModel = hiltViewModel()) {
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()

    when (isSignedIn) {
        null -> Box(Modifier.fillMaxSize().background(PadyakColors.Background)) // checking...
        false -> AuthRoute()
        true -> SignedInApp(viewModel)
    }
}

/** The main app: tabs, feed, rides... */
@Composable
private fun SignedInApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val showSos by viewModel.showSos.collectAsStateWithLifecycle()
    val activeRide by viewModel.activeRide.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // A crash alert started (real or test): jump to the full-screen SOS screen.
    LaunchedEffect(showSos) {
        if (showSos && navController.currentDestination?.route != SOS_ROUTE) {
            navController.navigate(SOS_ROUTE)
        }
    }

    // The bottom bar is only shown on the main tabs.
    val currentTab = BottomTab.entries.find { it.route == currentRoute }
    val showBottomBar = currentTab != null

    Scaffold(
        containerColor = PadyakColors.Background,
        contentWindowInsets = WindowInsets(0), // each screen handles its own system bars
        bottomBar = {
            if (showBottomBar) {
                Column {
                    // A ride is still recording in the background: show it above the tabs.
                    activeRide?.let { ride ->
                        RecordingBar(ride = ride, onClick = { navController.navigate(RECORD_ROUTE) })
                    }
                    PadyakBottomBar(
                        currentTab = currentTab,
                        onTabClick = { tab -> navController.navigateToTab(tab) },
                        onRecordClick = { navController.navigate(RECORD_ROUTE) },
                    )
                }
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
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
