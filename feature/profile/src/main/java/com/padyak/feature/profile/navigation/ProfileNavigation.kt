package com.padyak.feature.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.padyak.feature.profile.ProfileRoute

const val PROFILE_ROUTE = "profile"

fun NavGraphBuilder.profileScreen(onOpenSafety: () -> Unit) {
    composable(PROFILE_ROUTE) {
        ProfileRoute(onOpenSafety = onOpenSafety)
    }
}
