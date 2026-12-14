package com.padyak.core.data.di

import com.padyak.core.data.repository.CrashAlertRepositoryImpl
import com.padyak.core.data.repository.FirebaseAuthRepository
import com.padyak.core.data.repository.FirestoreFeedRepository
import com.padyak.core.data.repository.FirestoreGroupRideRepository
import com.padyak.core.data.repository.FirestoreProfileRepository
import com.padyak.core.data.repository.FirestoreRideHistoryRepository
import com.padyak.core.data.repository.FirestoreSafetyRepository
import com.padyak.core.data.repository.RideTrackingRepositoryImpl
import com.padyak.core.domain.repository.AuthRepository
import com.padyak.core.domain.repository.CrashAlertRepository
import com.padyak.core.domain.repository.FeedRepository
import com.padyak.core.domain.repository.GroupRideRepository
import com.padyak.core.domain.repository.ProfileRepository
import com.padyak.core.domain.repository.RideHistoryRepository
import com.padyak.core.domain.repository.RideTrackingRepository
import com.padyak.core.domain.repository.SafetyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Tells Hilt which implementation to use for each repository interface.
 * The Fake* classes are still here if you want to run without Firebase.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FirestoreFeedRepository): FeedRepository

    @Binds
    @Singleton
    abstract fun bindGroupRideRepository(impl: FirestoreGroupRideRepository): GroupRideRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: FirestoreProfileRepository): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindRideHistoryRepository(impl: FirestoreRideHistoryRepository): RideHistoryRepository

    // Real GPS. For a demo without moving, bind FakeRideTrackingRepository here instead.
    @Binds
    @Singleton
    abstract fun bindRideTrackingRepository(impl: RideTrackingRepositoryImpl): RideTrackingRepository

    @Binds
    @Singleton
    abstract fun bindSafetyRepository(impl: FirestoreSafetyRepository): SafetyRepository

    @Binds
    @Singleton
    abstract fun bindCrashAlertRepository(impl: CrashAlertRepositoryImpl): CrashAlertRepository
}
