package com.padyak.core.domain.model

data class RecentRide(
    val title: String,
    val distanceKm: Double,
)

data class UserProfile(
    val name: String,
    val initials: String,
    val location: String,
    val clubName: String,
    val followers: Int,
    val following: Int,
    val monthLabel: String,
    val monthlyDistanceKm: Int,
    val monthlyRides: Int,
    val monthlyClimbMeters: Int,
    val weeklyDistanceKm: List<Int>, // Monday to Sunday
    val recentRides: List<RecentRide>,
)
