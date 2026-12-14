package com.padyak.core.data.sample

import com.padyak.core.domain.model.EmergencyContact
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.model.RecentRide
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.RideStop
import com.padyak.core.domain.model.RoutePoint
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.model.StopType
import com.padyak.core.domain.model.UserProfile

/**
 * Fake data for v1 so every screen works without a backend.
 * Replace the Fake*Repository classes with real ones (Firebase, Room, API) later.
 */
internal object SampleData {

    private val lingayenLoop = listOf(
        RoutePoint(0.11f, 0.82f), RoutePoint(0.20f, 0.54f), RoutePoint(0.34f, 0.47f),
        RoutePoint(0.49f, 0.61f), RoutePoint(0.63f, 0.39f), RoutePoint(0.77f, 0.42f),
        RoutePoint(0.86f, 0.24f),
    )

    private val coastalRoute = listOf(
        RoutePoint(0.87f, 0.85f), RoutePoint(0.74f, 0.75f), RoutePoint(0.59f, 0.70f),
        RoutePoint(0.44f, 0.59f), RoutePoint(0.31f, 0.50f), RoutePoint(0.18f, 0.43f),
        RoutePoint(0.10f, 0.32f),
    )

    private val shortLoop = listOf(
        RoutePoint(0.15f, 0.70f), RoutePoint(0.35f, 0.40f), RoutePoint(0.60f, 0.35f),
        RoutePoint(0.80f, 0.55f), RoutePoint(0.55f, 0.75f), RoutePoint(0.15f, 0.70f),
    )

    val posts = listOf(
        RidePost(
            id = "post-1",
            authorName = "Jao Reyes",
            authorInitials = "JR",
            subtitle = "Dagupan Pedal Crew · 2h ago · Lingayen",
            title = "Sunrise loop sa Lingayen Gulf",
            stats = RideStats(
                distanceKm = 42.6,
                movingTimeSeconds = 6480,
                averageSpeedKmh = 23.7,
                maxSpeedKmh = 41.2,
                elevationGainMeters = 286,
            ),
            route = lingayenLoop,
            rideOnCount = 38,
            commentCount = 6,
            isRideOnByMe = false,
        ),
        RidePost(
            id = "post-2",
            authorName = "Mika Santos",
            authorInitials = "MS",
            subtitle = "Solo ride · 5h ago · Urdaneta",
            title = "First 50K! Kape stop sa Binalonan",
            stats = RideStats(
                distanceKm = 51.3,
                movingTimeSeconds = 9000,
                averageSpeedKmh = 20.5,
                maxSpeedKmh = 36.8,
                elevationGainMeters = 140,
            ),
            route = shortLoop,
            rideOnCount = 54,
            commentCount = 12,
            isRideOnByMe = true,
        ),
    )

    val groupRides = listOf(
        GroupRide(
            id = "ride-1",
            title = "Dagupan → Bolinao coastal",
            hostName = "Dagupan Pedal Crew",
            dayLabel = "SAT",
            timeLabel = "5:30",
            dateLabel = "SAT, DEC 5 · 5:30 AM",
            distanceKm = 68,
            pace = Pace.MODERATE,
            paceRange = "22–26 km/h",
            climbMeters = 310,
            joinedCount = 12,
            isJoinedByMe = false,
            isNoDrop = true,
            stops = listOf(
                RideStop(StopType.MEET_UP, "Dagupan City Plaza, 5:15 AM"),
                RideStop(StopType.REGROUP, "Lingayen Capitol · km 15"),
                RideStop(StopType.KAPE_STOP, "Alaminos · km 45"),
                RideStop(StopType.FINISH, "Bolinao Lighthouse"),
            ),
            route = coastalRoute,
        ),
        GroupRide(
            id = "ride-2",
            title = "Calasiao puto kape ride",
            hostName = "Calasiao Chill Riders",
            dayLabel = "SUN",
            timeLabel = "6:00",
            dateLabel = "SUN, DEC 6 · 6:00 AM",
            distanceKm = 25,
            pace = Pace.CHILL,
            paceRange = "15–18 km/h",
            climbMeters = 40,
            joinedCount = 8,
            isJoinedByMe = false,
            isNoDrop = true,
            stops = listOf(
                RideStop(StopType.MEET_UP, "Calasiao Church, 5:45 AM"),
                RideStop(StopType.KAPE_STOP, "Puto stalls, Calasiao"),
                RideStop(StopType.FINISH, "Calasiao Church"),
            ),
            route = shortLoop,
        ),
        GroupRide(
            id = "ride-3",
            title = "Urdaneta night ride",
            hostName = "Urdaneta Night Owls",
            dayLabel = "WED",
            timeLabel = "7:30",
            dateLabel = "WED, DEC 9 · 7:30 PM",
            distanceKm = 30,
            pace = Pace.MODERATE,
            paceRange = "20–24 km/h",
            climbMeters = 60,
            joinedCount = 15,
            isJoinedByMe = false,
            isNoDrop = false,
            stops = listOf(
                RideStop(StopType.MEET_UP, "Urdaneta City Hall, 7:15 PM"),
                RideStop(StopType.FINISH, "Urdaneta City Hall"),
            ),
            route = shortLoop,
        ),
        GroupRide(
            id = "ride-4",
            title = "Alaminos climb + Hundred Islands",
            hostName = "Pangasinan Climbers",
            dayLabel = "SUN",
            timeLabel = "4:30",
            dateLabel = "SUN, DEC 13 · 4:30 AM",
            distanceKm = 95,
            pace = Pace.FAST,
            paceRange = "28–32 km/h",
            climbMeters = 820,
            joinedCount = 6,
            isJoinedByMe = false,
            isNoDrop = false,
            stops = listOf(
                RideStop(StopType.MEET_UP, "Lingayen Capitol, 4:15 AM"),
                RideStop(StopType.REGROUP, "Sual · km 40"),
                RideStop(StopType.FINISH, "Hundred Islands wharf"),
            ),
            route = coastalRoute,
        ),
    )

    val profile = UserProfile(
        name = "Jao Reyes",
        initials = "JR",
        location = "Dagupan",
        clubName = "Dagupan Pedal Crew",
        followers = 248,
        following = 190,
        monthLabel = "Dec 2026",
        monthlyDistanceKm = 312,
        monthlyRides = 14,
        monthlyClimbMeters = 2840,
        weeklyDistanceKm = listOf(12, 0, 25, 8, 0, 42, 30),
        recentRides = listOf(
            RecentRide("Sunrise loop sa Lingayen Gulf", 42.6),
            RecentRide("Calasiao kape ride", 24.8),
        ),
    )

    val safetySettings = SafetySettings(
        isCrashDetectionOn = true,
        contacts = listOf(
            EmergencyContact(name = "Mama", phone = "+63 900 000 0001"),
            EmergencyContact(name = "Kuya Ben", phone = "+63 900 000 0002"),
        ),
        notifyRideGroupName = "Dagupan Pedal Crew",
    )
}
