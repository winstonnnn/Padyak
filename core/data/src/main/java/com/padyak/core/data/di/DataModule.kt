package com.padyak.core.data.di

import com.padyak.core.data.repository.FakeFeedRepository
import com.padyak.core.data.repository.FakeGroupRideRepository
import com.padyak.core.data.repository.FakeProfileRepository
import com.padyak.core.data.repository.FakeSafetyRepository
import com.padyak.core.data.repository.RideTrackingRepositoryImpl
import com.padyak.core.domain.repository.FeedRepository
import com.padyak.core.domain.repository.GroupRideRepository
import com.padyak.core.domain.repository.ProfileRepository
import com.padyak.core.domain.repository.RideTrackingRepository
import com.padyak.core.domain.repository.SafetyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Tells Hilt which implementation to use for each repository interface. */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FakeFeedRepository): FeedRepository

    @Binds
    @Singleton
    abstract fun bindGroupRideRepository(impl: FakeGroupRideRepository): GroupRideRepository

    // Real GPS. For a demo without moving, bind FakeRideTrackingRepository here instead.
    @Binds
    @Singleton
    abstract fun bindRideTrackingRepository(impl: RideTrackingRepositoryImpl): RideTrackingRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: FakeProfileRepository): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindSafetyRepository(impl: FakeSafetyRepository): SafetyRepository
}
