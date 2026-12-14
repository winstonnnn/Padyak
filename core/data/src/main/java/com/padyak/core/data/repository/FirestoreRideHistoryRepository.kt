package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.toFirestorePath
import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.PostVisibility
import com.padyak.core.domain.repository.RideHistoryRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Every ride the user records: users/{uid}/rides/{rideId}. Only the owner can read it. */
@Singleton
class FirestoreRideHistoryRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : RideHistoryRepository {

    override suspend fun saveRide(title: String, ride: FinishedRide, visibility: PostVisibility) {
        val uid = auth.currentUser?.uid ?: return
        val rideDoc = mapOf(
            "title" to title,
            "distanceKm" to ride.stats.distanceKm,
            "movingTimeSeconds" to ride.stats.movingTimeSeconds,
            "elevationGainMeters" to ride.stats.elevationGainMeters,
            "visibility" to visibility.name,
            "path" to ride.path.toFirestorePath(), // full GPS route, so we can show it on a map later
            "createdAt" to FieldValue.serverTimestamp(),
        )
        firestore.collection(Collections.USERS).document(uid)
            .collection(Collections.RIDES)
            .add(rideDoc)
    }
}
