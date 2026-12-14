package com.padyak.feature.safety.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.padyak.feature.safety.sos.SosRoute

const val SOS_ROUTE = "sos"

fun NavGraphBuilder.safetyScreens(onBack: () -> Unit) {
    composable(SOS_ROUTE) {
        SosRoute(onBack = onBack)
    }
}
