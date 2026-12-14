package com.padyak.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.padyak.core.data.firebase.Collections
import com.padyak.core.data.firebase.initialsOf
import com.padyak.core.data.firebase.observe
import com.padyak.core.domain.model.RecentRide
import com.padyak.core.domain.model.UserProfile
import com.padyak.core.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * Profile = users/{uid} document + stats calculated from users/{uid}/rides.
 */
@Singleton
class FirestoreProfileRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        val userDoc = firestore.collection(Collections.USERS).document(uid)
        val rides = userDoc.collection(Collections.RIDES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(RIDES_TO_READ)

        return combine(userDoc.observe(), rides.observe()) { user, rideSnapshot ->
            buildProfile(user, rideSnapshot.documents.map { it.toRideEntry() })
        }
    }

    /** One saved ride, with only what the profile needs. */
    private data class RideEntry(val title: String, val date: LocalDate, val km: Double, val climbMeters: Int)

    private fun DocumentSnapshot.toRideEntry(): RideEntry {
        val date = getTimestamp("createdAt")?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
            ?: LocalDate.now() // not confirmed by the server yet = today
        return RideEntry(
            title = getString("title").orEmpty(),
            date = date,
            km = getDouble("distanceKm") ?: 0.0,
            climbMeters = (getLong("elevationGainMeters") ?: 0L).toInt(),
        )
    }

    private fun buildProfile(user: DocumentSnapshot, rides: List<RideEntry>): UserProfile {
        val today = LocalDate.now()
        val thisMonth = rides.filter { it.date.year == today.year && it.date.month == today.month }

        // Monday to Sunday of the current week
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weeklyKm = (0L..6L).map { dayOffset ->
            val day = monday.plusDays(dayOffset)
            rides.filter { it.date == day }.sumOf { it.km }.roundToInt()
        }

        val name = user.getString("name") ?: auth.currentUser?.email?.substringBefore("@").orEmpty()
        return UserProfile(
            name = name,
            initials = user.getString("initials") ?: initialsOf(name),
            location = user.getString("location").orEmpty(),
            clubName = user.getString("clubName").orEmpty(),
            followers = (user.getLong("followers") ?: 0L).toInt(),
            following = (user.getLong("following") ?: 0L).toInt(),
            monthLabel = today.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)),
            monthlyDistanceKm = thisMonth.sumOf { it.km }.roundToInt(),
            monthlyRides = thisMonth.size,
            monthlyClimbMeters = thisMonth.sumOf { it.climbMeters },
            weeklyDistanceKm = weeklyKm,
            recentRides = rides.take(3).map { RecentRide(it.title, it.km) },
        )
    }

    private companion object {
        const val RIDES_TO_READ = 200L // plenty for one month of rides
    }
}
