package com.padyak.core.domain.repository

import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

// Repository interfaces live in the domain layer.
// The data layer implements them, so the domain never knows WHERE data comes from.

interface FeedRepository {
    fun observePosts(): Flow<List<RidePost>>
    suspend fun toggleRideOn(postId: String)
    suspend fun addPost(post: RidePost)
}

interface GroupRideRepository {
    fun observeGroupRides(): Flow<List<GroupRide>>
    fun observeGroupRide(id: String): Flow<GroupRide?>
    suspend fun toggleJoin(id: String)
}

interface RideTrackingRepository {
    fun observeSession(): Flow<RideSession>
    fun observeLastFinishedRide(): Flow<FinishedRide?>
    fun start()
    fun pause()
    fun resume()
    fun finish()
}

interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile>
}

interface SafetyRepository {
    fun observeSettings(): Flow<SafetySettings>
    suspend fun sendSosAlert(locationLabel: String)
}
