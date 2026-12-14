package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.UserProfile
import com.padyak.core.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    operator fun invoke(): Flow<UserProfile> = repository.observeProfile()
}
