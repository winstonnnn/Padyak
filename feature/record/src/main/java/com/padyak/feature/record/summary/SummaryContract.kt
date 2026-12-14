package com.padyak.feature.record.summary

import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.PostVisibility

data class SummaryState(
    val ride: FinishedRide? = null,
    val title: String = "Morning ride",
    val visibility: PostVisibility = PostVisibility.EVERYONE,
    val isSaving: Boolean = false,
)

sealed interface SummaryIntent {
    data class TitleChanged(val title: String) : SummaryIntent
    data class VisibilityChanged(val visibility: PostVisibility) : SummaryIntent
    data object PostClicked : SummaryIntent
    data object SavePrivatelyClicked : SummaryIntent
    data object AddPhotosClicked : SummaryIntent
    data object BackClicked : SummaryIntent
}

sealed interface SummaryEffect {
    data object RideSaved : SummaryEffect
    data object GoBack : SummaryEffect
    data class ShowMessage(val message: String) : SummaryEffect
}
