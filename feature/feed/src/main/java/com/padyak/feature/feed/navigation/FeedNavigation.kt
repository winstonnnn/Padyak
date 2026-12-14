package com.padyak.feature.feed.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.padyak.feature.feed.FeedRoute

const val FEED_ROUTE = "feed"

fun NavGraphBuilder.feedScreen(onOpenGroupRide: (String) -> Unit) {
    composable(FEED_ROUTE) {
        FeedRoute(onOpenGroupRide = onOpenGroupRide)
    }
}
