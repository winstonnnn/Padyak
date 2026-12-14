package com.padyak.feature.record.summary

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.PostVisibility
import com.padyak.core.domain.usecase.GetLastFinishedRideUseCase
import com.padyak.core.domain.usecase.SaveRideUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    getLastFinishedRide: GetLastFinishedRideUseCase,
    private val saveRide: SaveRideUseCase,
) : MviViewModel<SummaryState, SummaryIntent, SummaryEffect>(SummaryState()) {

    init {
        viewModelScope.launch {
            getLastFinishedRide().collect { ride -> setState { copy(ride = ride) } }
        }
    }

    override fun onIntent(intent: SummaryIntent) {
        when (intent) {
            is SummaryIntent.TitleChanged -> setState { copy(title = intent.title) }
            is SummaryIntent.VisibilityChanged -> setState { copy(visibility = intent.visibility) }
            SummaryIntent.PostClicked -> save(currentState.visibility)
            SummaryIntent.SavePrivatelyClicked -> save(PostVisibility.ONLY_ME)
            SummaryIntent.AddPhotosClicked -> sendEffect(SummaryEffect.ShowMessage("Photo upload comes after v1"))
            SummaryIntent.BackClicked -> sendEffect(SummaryEffect.GoBack)
        }
    }

    private fun save(visibility: PostVisibility) {
        if (currentState.isSaving) return
        setState { copy(isSaving = true) }
        viewModelScope.launch {
            saveRide(title = currentState.title, visibility = visibility)
            setState { copy(isSaving = false) }
            sendEffect(SummaryEffect.RideSaved)
        }
    }
}
