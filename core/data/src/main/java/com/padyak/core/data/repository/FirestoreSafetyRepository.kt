package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.observe
import com.padyak.core.domain.model.EmergencyContact
import com.padyak.core.domain.model.SafetySettings
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Safety settings in users/{uid}/private/safety.
 * A separate "private" document so other riders can never read your contacts' numbers.
 */
@Singleton
class FirestoreSafetyRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : SafetyRepository {

    private fun safetyDoc() = auth.currentUser?.uid?.let { uid ->
        firestore.collection(Collections.USERS).document(uid)
            .collection(Collections.PRIVATE).document(SAFETY_DOC)
    }

    override fun observeSettings(): Flow<SafetySettings> {
        val doc = safetyDoc() ?: return emptyFlow()
        return doc.observe().map { snapshot ->
            val contacts = (snapshot.get("contacts") as? List<*>).orEmpty().mapNotNull { item ->
                val map = item as? Map<*, *> ?: return@mapNotNull null
                EmergencyContact(
                    name = map["name"] as? String ?: return@mapNotNull null,
                    phone = map["phone"] as? String ?: return@mapNotNull null,
                )
            }
            SafetySettings(
                isCrashDetectionOn = snapshot.getBoolean("crashDetectionOn") ?: true, // on by default
                contacts = contacts,
            )
        }
    }

    override suspend fun setCrashDetectionOn(isOn: Boolean) {
        safetyDoc()?.set(mapOf("crashDetectionOn" to isOn), SetOptions.merge())
    }

    override suspend fun addContact(contact: EmergencyContact) {
        safetyDoc()?.set(mapOf("contacts" to FieldValue.arrayUnion(contact.toMap())), SetOptions.merge())
    }

    override suspend fun removeContact(contact: EmergencyContact) {
        safetyDoc()?.update("contacts", FieldValue.arrayRemove(contact.toMap()))
    }

    private fun EmergencyContact.toMap() = mapOf("name" to name, "phone" to phone)

    private companion object {
        const val SAFETY_DOC = "safety"
    }
}
