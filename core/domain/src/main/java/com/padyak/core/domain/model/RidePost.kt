package com.padyak.core.domain.model

/** A ride shared to the feed. */
data class RidePost(
    val id: String,
    val authorName: String,
    val authorInitials: String,
    val subtitle: String, // e.g. "Dagupan Pedal Crew · 2h ago · Lingayen"
    val title: String,
    val stats: RideStats?, // null for photo-only posts
    val route: List<RoutePoint>,
    val rideOnCount: Int,
    val commentCount: Int,
    val isRideOnByMe: Boolean,
)
