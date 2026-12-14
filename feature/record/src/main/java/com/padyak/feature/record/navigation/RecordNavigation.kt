package com.padyak.feature.record.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.padyak.feature.record.record.RecordRoute
import com.padyak.feature.record.summary.SummaryRoute

const val RECORD_ROUTE = "record"
const val RIDE_SUMMARY_ROUTE = "ride_summary"

fun NavGraphBuilder.recordScreens(
    onOpenSummary: () -> Unit,
    onRideSaved: () -> Unit,
    onBack: () -> Unit,
) {
    composable(RECORD_ROUTE) {
        RecordRoute(onOpenSummary = onOpenSummary, onBack = onBack)
    }
    composable(RIDE_SUMMARY_ROUTE) {
        SummaryRoute(onRideSaved = onRideSaved, onBack = onBack)
    }
}
