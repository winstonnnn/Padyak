package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.observe
import com.padyak.core.data.firebase.toGroupRide
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.repository.GroupRideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Group rides stored in Firestore: groupRides/{rideId}, with a "participants" list of user ids. */
@Singleton
class FirestoreGroupRideRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : GroupRideRepository {

    private val rides get() = firestore.collection(Collections.GROUP_RIDES)

    override fun observeGroupRides(): Flow<List<GroupRide>> =
        rides.orderBy("startsAt", Query.Direction.ASCENDING)
            .observe()
            .map { snapshot -> snapshot.documents.map { it.toGroupRide(auth.currentUser?.uid) } }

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
}
