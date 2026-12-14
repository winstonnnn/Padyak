package com.padyak.core.data.firebase

import android.util.Log
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/*
 * Note on writes: Firestore saves changes on the phone first and syncs when online.
 * So we don't wait (.await()) for writes; the app keeps working with weak signal.
 */

/** Firestore collection names, in one place. */
object Collections {
    const val USERS = "users"
    const val RIDES = "rides" // users/{uid}/rides: the rider's own history
    const val PRIVATE = "private" // users/{uid}/private/...: only the owner can read
    const val POSTS = "posts"
    const val GROUP_RIDES = "groupRides"
}

/** Live updates of a query as a Flow. Stops listening when the collector stops. */
fun Query.observe(): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            // Usually missing security rules or a signed-out user. Stop quietly instead of crashing.
            Log.w("Firestore", "Listening failed", error)
            close()
        } else if (snapshot != null) {
            trySend(snapshot)
        }
    }
    awaitClose { registration.remove() }
}

/** Live updates of a single document as a Flow. */
fun DocumentReference.observe(): Flow<DocumentSnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            // Usually missing security rules or a signed-out user. Stop quietly instead of crashing.
            Log.w("Firestore", "Listening failed", error)
            close()
        } else if (snapshot != null) {
            trySend(snapshot)
        }
    }
    awaitClose { registration.remove() }
}
