package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.CrashAlert
import com.padyak.core.domain.model.EmergencyContact
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.repository.CrashAlertRepository
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ---------- Settings ----------

class GetSafetySettingsUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    operator fun invoke(): Flow<SafetySettings> = repository.observeSettings()
}

class SetCrashDetectionUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    suspend operator fun invoke(isOn: Boolean) = repository.setCrashDetectionOn(isOn)
}

class AddEmergencyContactUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    /** Returns an error message, or null when the contact was added. */
    suspend operator fun invoke(name: String, phone: String): String? {
        val cleanName = name.trim()
        val cleanPhone = phone.filter { it.isDigit() || it == '+' }
        return when {
            cleanName.isEmpty() -> "Enter a name"
            cleanPhone.count { it.isDigit() } < 10 -> "Enter a valid mobile number, e.g. 09171234567"
            else -> {
                repository.addContact(EmergencyContact(cleanName, cleanPhone))
                null
            }
        }
    }
}

class RemoveEmergencyContactUseCase @Inject constructor(
    private val repository: SafetyRepository,
) {
    suspend operator fun invoke(contact: EmergencyContact) = repository.removeContact(contact)
}

// ---------- Crash alert ----------

class ObserveCrashAlertUseCase @Inject constructor(
    private val repository: CrashAlertRepository,
) {
    operator fun invoke(): Flow<CrashAlert> = repository.observeAlert()
}

class StartCrashTestUseCase @Inject constructor(
    private val repository: CrashAlertRepository,
) {
    operator fun invoke() = repository.startTest()
}

class CancelCrashAlertUseCase @Inject constructor(
    private val repository: CrashAlertRepository,
) {
    operator fun invoke() = repository.imOkay()
}

class SendCrashAlertNowUseCase @Inject constructor(
    private val repository: CrashAlertRepository,
) {
    operator fun invoke() = repository.sendNow()
}

class DismissCrashAlertUseCase @Inject constructor(
    private val repository: CrashAlertRepository,
) {
    operator fun invoke() = repository.dismiss()
}
