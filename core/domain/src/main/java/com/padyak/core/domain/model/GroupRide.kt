package com.padyak.core.domain.model

enum class Pace(val label: String) {
    CHILL("Chill"),
    MODERATE("Moderate"),
    FAST("Fast"),
}

enum class StopType(val label: String) {
    MEET_UP("Meet-up"),
    REGROUP("Regroup"),
    KAPE_STOP("Kape stop"),
    FINISH("Finish"),
}

data class RideStop(
    val type: StopType,
    val description: String, // e.g. "Dagupan City Plaza, 5:15 AM"
)

/** A ride that a club or rider hosts and others can join. */
data class GroupRide(
    val id: String,
    val title: String,
    val hostName: String,
    val dayLabel: String,   // "SAT"
    val timeLabel: String,  // "5:30"
    val dateLabel: String,  // "SAT, DEC 5 · 5:30 AM"
    val distanceKm: Int,
    val pace: Pace,
    val paceRange: String,  // "22–26 km/h"
    val climbMeters: Int,
    val joinedCount: Int,
    val isJoinedByMe: Boolean,
    val isNoDrop: Boolean,
    val stops: List<RideStop>,
    val route: List<RoutePoint>,
)

/** What the rider fills in on the "Create group ride" screen. */
data class NewGroupRide(
    val title: String,
    val startsAtMillis: Long, // date + time of the ride
    val meetUpPlace: String,
    val finishPlace: String, // optional, can be blank
    val distanceKm: Int,
    val pace: Pace,
    val isNoDrop: Boolean,
)
