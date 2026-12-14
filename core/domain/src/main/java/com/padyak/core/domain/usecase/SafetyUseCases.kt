package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSafetySettingsUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    operator fun invoke(): Flow<SafetySettings> = repository.observeSettings()
}

class SendSosAlertUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    suspend operator fun invoke(locationLabel: String) = repository.sendSosAlert(locationLabel)
}
