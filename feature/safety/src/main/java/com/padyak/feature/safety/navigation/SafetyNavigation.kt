package com.padyak.feature.safety.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.padyak.feature.safety.settings.SafetySettingsRoute
import com.padyak.feature.safety.sos.SosRoute

/** Safety tab: crash detection on/off and emergency contacts. */
const val SAFETY_ROUTE = "safety"

/** Full-screen crash alert. The app opens it by itself when an alert starts. */
const val SOS_ROUTE = "sos"

fun NavGraphBuilder.safetyScreens(onBack: () -> Unit) {
    composable(SAFETY_ROUTE) {
        SafetySettingsRoute()
    }
    composable(SOS_ROUTE) {
        SosRoute(onBack = onBack)
    }
}
