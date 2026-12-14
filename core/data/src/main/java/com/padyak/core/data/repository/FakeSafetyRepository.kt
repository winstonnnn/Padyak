package com.padyak.core.data.repository

import com.padyak.core.data.sample.SampleData
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeSafetyRepository @Inject constructor() : SafetyRepository {

    override fun observeSettings(): Flow<SafetySettings> = flowOf(SampleData.safetySettings)

    override suspend fun sendSosAlert(locationLabel: String) {
        // TODO: send SMS with a live map link and notify the ride group.
        delay(500)
    }
}
