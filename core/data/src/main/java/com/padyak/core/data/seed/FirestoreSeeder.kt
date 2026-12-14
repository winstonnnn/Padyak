package com.padyak.core.data.seed

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.toFirestore
import com.padyak.core.data.sample.SampleData
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DEBUG ONLY: fills an empty Firestore with the sample group rides,
 * so the Rides tab isn't empty while there's no "Create ride" screen yet.
 */
@Singleton
class FirestoreSeeder @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {
    suspend fun seedGroupRidesIfEmpty() {
        val uid = auth.currentUser?.uid ?: return
        val groupRides = firestore.collection(Collections.GROUP_RIDES)
        val alreadyHasRides = !groupRides.limit(1).get().await().isEmpty
        if (alreadyHasRides) return

        SampleData.groupRides.forEachIndexed { index, ride ->
            val startsAt = Timestamp(Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(index + 1L)))
            groupRides.add(ride.toFirestore(startsAt, hostId = uid)).await()
        }
    }
}
