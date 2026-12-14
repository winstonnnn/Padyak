package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.NewProfile
import com.padyak.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveIsSignedInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.observeIsSignedIn()
}

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> =
        repository.signIn(email.trim(), password)
}

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String, profile: NewProfile): Result<Unit> =
        repository.signUp(
            email = email.trim(),
            password = password,
            profile = profile.copy(
                name = profile.name.trim(),
                location = profile.location.trim(),
                clubName = profile.clubName.trim(),
            ),
        )
}

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke() = repository.signOut()
}
