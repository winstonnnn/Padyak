package com.padyak.core.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.observe
import com.padyak.core.data.firebase.paceRangeOf
import com.padyak.core.data.firebase.toGroupRide
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.NewGroupRide
import com.padyak.core.domain.model.StopType
import com.padyak.core.domain.repository.GroupRideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Group rides stored in Firestore: groupRides/{rideId}, with a "participants" list of user ids. */
@Singleton
class FirestoreGroupRideRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : GroupRideRepository {

    private val rides get() = firestore.collection(Collections.GROUP_RIDES)

    /** Upcoming rides, plus rides that started in the last few hours. */
    override fun observeGroupRides(): Flow<List<GroupRide>> {
        val showFrom = Timestamp(Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(6)))
        return rides.whereGreaterThanOrEqualTo("startsAt", showFrom)
            .orderBy("startsAt", Query.Direction.ASCENDING)
            .observe()
            .map { snapshot -> snapshot.documents.map { it.toGroupRide(auth.currentUser?.uid) } }
    }

    override fun observeGroupRide(id: String): Flow<GroupRide?> =
        rides.document(id)
            .observe()
            .map { doc -> if (doc.exists()) doc.toGroupRide(auth.currentUser?.uid) else null }

    override suspend fun toggleJoin(id: String) {
        val uid = auth.currentUser?.uid ?: return
        val doc = rides.document(id)
        val snapshot = runCatching { doc.get().await() }.getOrNull() ?: return
        val participants = snapshot.get("participants") as? List<*> ?: emptyList<String>()

        val change = if (uid in participants) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        doc.update("participants", change)
    }

    override suspend fun createGroupRide(ride: NewGroupRide): String {
        val uid = checkNotNull(auth.currentUser?.uid) { "Sign in first" }
        val user = runCatching { firestore.collection(Collections.USERS).document(uid).get().await() }.getOrNull()
        val hostName = user?.getString("clubName")?.takeIf { it.isNotBlank() }
            ?: user?.getString("name")
            ?: "Padyak rider"

        val start = Instant.ofEpochMilli(ride.startsAtMillis).atZone(ZoneId.systemDefault())
        val time = start.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)) // "5:30 AM"

        val stops = buildList {
            add(mapOf("type" to StopType.MEET_UP.name, "description" to "${ride.meetUpPlace}, $time"))
            if (ride.finishPlace.isNotBlank()) {
                add(mapOf("type" to StopType.FINISH.name, "description" to ride.finishPlace))
            }
        }

        val rideDoc = mapOf(
            "hostId" to uid,
            "title" to ride.title,
            "hostName" to hostName,
            "dayLabel" to start.format(DateTimeFormatter.ofPattern("EEE", Locale.US)).uppercase(), // "SAT"
            "timeLabel" to start.format(DateTimeFormatter.ofPattern("h:mm", Locale.US)), // "5:30"
            "dateLabel" to start.format(DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a", Locale.US)).uppercase(),
            "distanceKm" to ride.distanceKm,
            "pace" to ride.pace.name,
            "paceRange" to paceRangeOf(ride.pace),
            "climbMeters" to 0, // unknown until someone rides it
            "isNoDrop" to ride.isNoDrop,
            "stops" to stops,
            "route" to emptyList<Any>(),
            "participants" to listOf(uid), // the host joins their own ride
            "startsAt" to Timestamp(Date(ride.startsAtMillis)),
        )

        val doc = rides.document() // the id is made on the phone, so this works offline
        doc.set(rideDoc)
        return doc.id
    }
}
