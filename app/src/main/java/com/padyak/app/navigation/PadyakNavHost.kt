package com.padyak.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.padyak.feature.feed.navigation.FEED_ROUTE
import com.padyak.feature.feed.navigation.feedScreen
import com.padyak.feature.grouprides.navigation.CREATE_GROUP_RIDE_ROUTE
import com.padyak.feature.grouprides.navigation.groupRidesScreens
import com.padyak.feature.grouprides.navigation.navigateToGroupRide
import com.padyak.feature.profile.navigation.profileScreen
import com.padyak.feature.record.navigation.RECORD_ROUTE
import com.padyak.feature.record.navigation.RIDE_SUMMARY_ROUTE
import com.padyak.feature.record.navigation.recordScreens
import com.padyak.feature.safety.navigation.SAFETY_ROUTE
import com.padyak.feature.safety.navigation.safetyScreens

/**
 * The whole navigation graph in one place.
 * Feature modules don't know each other; the app module connects them here.
 */
@Composable
fun PadyakNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = FEED_ROUTE,
        modifier = modifier,
    ) {
        feedScreen(
            onOpenGroupRide = { rideId -> navController.navigateToGroupRide(rideId) },
        )

        groupRidesScreens(
            onOpenRide = { rideId -> navController.navigateToGroupRide(rideId) },
            onCreateRide = { navController.navigate(CREATE_GROUP_RIDE_ROUTE) },
            onRideCreated = { rideId ->
                navController.popBackStack() // close the form
                navController.navigateToGroupRide(rideId)
            },
            onBack = { navController.popBackStack() },
        )

        recordScreens(
            onOpenSummary = {
                navController.navigate(RIDE_SUMMARY_ROUTE) {
                    popUpTo(RECORD_ROUTE) { inclusive = true } // back from summary skips the record screen
                }
            },
            onRideSaved = { navController.popBackStack(FEED_ROUTE, inclusive = false) },
            onBack = { navController.popBackStack() },
        )

        safetyScreens(
            onBack = { navController.popBackStack() },
        )

        profileScreen(
            onOpenSafety = { navController.navigate(SAFETY_ROUTE) },
        )
    }
}
