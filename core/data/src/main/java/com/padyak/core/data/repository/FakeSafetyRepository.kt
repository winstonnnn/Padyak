package com.padyak.core.data.repository

import com.padyak.core.data.sample.SampleData
import com.padyak.core.domain.model.EmergencyContact
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** In-memory safety settings for demos. Real data: [FirestoreSafetyRepository]. */
@Singleton
class FakeSafetyRepository @Inject constructor() : SafetyRepository {

    private val settings = MutableStateFlow(SampleData.safetySettings)

    override fun observeSettings(): Flow<SafetySettings> = settings

    override suspend fun setCrashDetectionOn(isOn: Boolean) {
        settings.update { it.copy(isCrashDetectionOn = isOn) }
    }

    override suspend fun addContact(contact: EmergencyContact) {
        settings.update { it.copy(contacts = it.contacts + contact) }
    }

    override suspend fun removeContact(contact: EmergencyContact) {
        settings.update { it.copy(contacts = it.contacts - contact) }
    }
}
