package com.padyak.core.data.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.padyak.core.domain.model.GeoPoint
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.RideStop
import com.padyak.core.domain.model.RoutePoint
import com.padyak.core.domain.model.StopType

// Converts Firestore documents <-> domain models.
// We read fields by name (no reflection), so it's easy to see what is stored.

// ---------- Route ----------

/** Keeps at most [maxPoints] points so a post stays small in Firestore. */
fun List<RoutePoint>.toFirestore(maxPoints: Int = 150): List<Map<String, Float>> {
    val step = (size / maxPoints).coerceAtLeast(1)
    val kept = filterIndexed { index, _ -> index % step == 0 || index == lastIndex }
    return kept.map { mapOf("x" to it.x, "y" to it.y) }
}

/** Keeps at most [maxPoints] GPS points (a Firestore document must stay under 1 MB). */
fun List<GeoPoint>.toFirestorePath(maxPoints: Int = 1_000): List<Map<String, Double>> {
    val step = (size / maxPoints).coerceAtLeast(1)
    val kept = filterIndexed { index, _ -> index % step == 0 || index == lastIndex }
    return kept.map { mapOf("lat" to it.latitude, "lng" to it.longitude) }
}

fun Any?.toRoutePoints(): List<RoutePoint> =
    (this as? List<*>).orEmpty().mapNotNull { item ->
        val map = item as? Map<*, *> ?: return@mapNotNull null
        val x = (map["x"] as? Number)?.toFloat() ?: return@mapNotNull null
        val y = (map["y"] as? Number)?.toFloat() ?: return@mapNotNull null
        RoutePoint(x, y)
    }

// ---------- Posts ----------

fun DocumentSnapshot.toRidePost(myUid: String?): RidePost {
    val rideOnBy = (get("rideOnBy") as? List<*>).orEmpty().filterIsInstance<String>()
    val subtitle = listOf(
        getString("clubName").orEmpty(),
        timeAgo(getTimestamp("createdAt")),
        getString("location").orEmpty(),
    ).filter { it.isNotBlank() }.joinToString(" · ")

    return RidePost(
        id = id,
        authorName = getString("authorName").orEmpty(),
        authorInitials = getString("authorInitials").orEmpty(),
        subtitle = subtitle,
        title = getString("title").orEmpty(),
        stats = RideStats(
            distanceKm = getDouble("distanceKm") ?: 0.0,
            movingTimeSeconds = getLong("movingTimeSeconds") ?: 0L,
            averageSpeedKmh = getDouble("averageSpeedKmh") ?: 0.0,
            maxSpeedKmh = getDouble("maxSpeedKmh") ?: 0.0,
            elevationGainMeters = (getLong("elevationGainMeters") ?: 0L).toInt(),
        ),
        route = get("route").toRoutePoints(),
        rideOnCount = rideOnBy.size,
        commentCount = (getLong("commentCount") ?: 0L).toInt(),
        isRideOnByMe = myUid != null && myUid in rideOnBy,
    )
}

// ---------- Group rides ----------

fun DocumentSnapshot.toGroupRide(myUid: String?): GroupRide {
    val participants = (get("participants") as? List<*>).orEmpty().filterIsInstance<String>()
    val stops = (get("stops") as? List<*>).orEmpty().mapNotNull { item ->
        val map = item as? Map<*, *> ?: return@mapNotNull null
        val type = runCatching { StopType.valueOf(map["type"] as String) }.getOrNull() ?: return@mapNotNull null
        RideStop(type, map["description"] as? String ?: "")
    }

    return GroupRide(
        id = id,
        title = getString("title").orEmpty(),
        hostName = getString("hostName").orEmpty(),
        dayLabel = getString("dayLabel").orEmpty(),
        timeLabel = getString("timeLabel").orEmpty(),
        dateLabel = getString("dateLabel").orEmpty(),
        distanceKm = (getLong("distanceKm") ?: 0L).toInt(),
        pace = runCatching { Pace.valueOf(getString("pace").orEmpty()) }.getOrDefault(Pace.MODERATE),
        paceRange = getString("paceRange").orEmpty(),
        climbMeters = (getLong("climbMeters") ?: 0L).toInt(),
        joinedCount = participants.size,
        isJoinedByMe = myUid != null && myUid in participants,
        isNoDrop = getBoolean("isNoDrop") ?: false,
        stops = stops,
        route = get("route").toRoutePoints(),
    )
}

fun GroupRide.toFirestore(startsAt: Timestamp, hostId: String): Map<String, Any> = mapOf(
    "hostId" to hostId,
    "title" to title,
    "hostName" to hostName,
    "dayLabel" to dayLabel,
    "timeLabel" to timeLabel,
    "dateLabel" to dateLabel,
    "distanceKm" to distanceKm,
    "pace" to pace.name,
    "paceRange" to paceRange,
    "climbMeters" to climbMeters,
    "isNoDrop" to isNoDrop,
    "stops" to stops.map { mapOf("type" to it.type.name, "description" to it.description) },
    "route" to route.toFirestore(),
    "participants" to emptyList<String>(),
    "startsAt" to startsAt,
)

/** Typical speed range shown for each pace. */
fun paceRangeOf(pace: Pace): String = when (pace) {
    Pace.CHILL -> "15–18 km/h"
    Pace.MODERATE -> "20–25 km/h"
    Pace.FAST -> "28–32 km/h"
}

// ---------- Helpers ----------

/** "Just now", "5m ago", "2h ago", "3d ago" */
fun timeAgo(timestamp: Timestamp?): String {
    // null = written on this phone but not confirmed by the server yet
    val millis = timestamp?.toDate()?.time ?: return "Just now"
    val minutes = (System.currentTimeMillis() - millis) / 60_000
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 60 * 24 -> "${minutes / 60}h ago"
        else -> "${minutes / (60 * 24)}d ago"
    }
}

/** "Jao Reyes" -> "JR" */
fun initialsOf(name: String): String =
    name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }
