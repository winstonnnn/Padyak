package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.initialsOf
import com.padyak.core.domain.model.NewProfile
import com.padyak.core.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Email + password sign-in with Firebase Auth. */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : AuthRepository {

    override fun observeIsSignedIn(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        auth.addAuthStateListener(listener) // also sends the current state right away
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        Unit
    }

    override suspend fun signUp(email: String, password: String, profile: NewProfile): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = checkNotNull(result.user?.uid)

        // Create the profile document: users/{uid}
        val userDoc = mapOf(
            "name" to profile.name,
            "initials" to initialsOf(profile.name),
            "location" to profile.location,
            "clubName" to profile.clubName,
            "followers" to 0,
            "following" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        firestore.collection(Collections.USERS).document(uid).set(userDoc).await()
        Unit
    }

    override fun signOut() = auth.signOut()
}
