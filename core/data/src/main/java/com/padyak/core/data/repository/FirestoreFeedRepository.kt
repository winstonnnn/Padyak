package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.observe
import com.padyak.core.data.firebase.toFirestore
import com.padyak.core.data.firebase.toRidePost
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Feed stored in Firestore: posts/{postId}
 * Only public rides are written here; private rides stay in users/{uid}/rides.
 */
@Singleton
class FirestoreFeedRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : FeedRepository {

    private val posts get() = firestore.collection(Collections.POSTS)

    override fun observePosts(): Flow<List<RidePost>> =
        posts.orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(FEED_SIZE)
            .observe()
            .map { snapshot -> snapshot.documents.map { it.toRidePost(auth.currentUser?.uid) } }

    override suspend fun toggleRideOn(postId: String) {
        val uid = auth.currentUser?.uid ?: return
        val doc = posts.document(postId)
        val snapshot = runCatching { doc.get().await() }.getOrNull() ?: return
        val rideOnBy = snapshot.get("rideOnBy") as? List<*> ?: emptyList<String>()

        val change = if (uid in rideOnBy) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        doc.update("rideOnBy", change)
    }

    override suspend fun addPost(post: RidePost) {
        val uid = auth.currentUser?.uid ?: return
        val user = runCatching { firestore.collection(Collections.USERS).document(uid).get().await() }.getOrNull()
        val stats = post.stats

        val postDoc = mapOf(
            "authorId" to uid,
            "authorName" to post.authorName,
            "authorInitials" to post.authorInitials,
            "clubName" to user?.getString("clubName").orEmpty(),
            "location" to user?.getString("location").orEmpty(),
            "title" to post.title,
            "distanceKm" to (stats?.distanceKm ?: 0.0),
            "movingTimeSeconds" to (stats?.movingTimeSeconds ?: 0L),
            "averageSpeedKmh" to (stats?.averageSpeedKmh ?: 0.0),
            "maxSpeedKmh" to (stats?.maxSpeedKmh ?: 0.0),
            "elevationGainMeters" to (stats?.elevationGainMeters ?: 0),
            "route" to post.route.toFirestore(),
            "rideOnBy" to emptyList<String>(),
            "commentCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        posts.add(postDoc)
    }

    private companion object {
        const val FEED_SIZE = 50L
    }
}
