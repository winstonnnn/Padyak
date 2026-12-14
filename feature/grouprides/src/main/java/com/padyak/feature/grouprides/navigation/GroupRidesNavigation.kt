package com.padyak.feature.grouprides.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.padyak.feature.grouprides.detail.GroupRideDetailRoute
import com.padyak.feature.grouprides.list.GroupRidesRoute

const val GROUP_RIDES_ROUTE = "group_rides"
const val RIDE_ID_ARG = "rideId"
private const val GROUP_RIDE_DETAIL_ROUTE = "group_ride/{$RIDE_ID_ARG}"

fun NavController.navigateToGroupRide(rideId: String) {
    navigate("group_ride/$rideId")
}

fun NavGraphBuilder.groupRidesScreens(
    onOpenRide: (String) -> Unit,
    onBack: () -> Unit,
) {
    composable(GROUP_RIDES_ROUTE) {
        GroupRidesRoute(onOpenRide = onOpenRide)
    }
    composable(
        route = GROUP_RIDE_DETAIL_ROUTE,
        arguments = listOf(navArgument(RIDE_ID_ARG) { type = NavType.StringType }),
    ) {
        GroupRideDetailRoute(onBack = onBack)
    }
}
