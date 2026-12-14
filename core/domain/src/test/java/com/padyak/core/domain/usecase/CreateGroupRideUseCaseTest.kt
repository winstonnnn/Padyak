package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.NewGroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.repository.GroupRideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateGroupRideUseCaseTest {

    /** Remembers what was saved instead of talking to Firestore. */
    private class FakeRepository : GroupRideRepository {
        var saved: NewGroupRide? = null
        override fun observeGroupRides(): Flow<List<GroupRide>> = emptyFlow()
        override fun observeGroupRide(id: String): Flow<GroupRide?> = emptyFlow()
        override suspend fun toggleJoin(id: String) = Unit
        override suspend fun createGroupRide(ride: NewGroupRide): String {
            saved = ride
            return "new-id"
        }
    }

    private val now = 1_000_000L
    private val validRide = NewGroupRide(
        title = "  Sunday kape ride ",
        startsAtMillis = now + 3_600_000,
        meetUpPlace = "Alcala plaza",
        finishPlace = "",
        distanceKm = 30,
        pace = Pace.CHILL,
        isNoDrop = true,
    )

    @Test
    fun `valid ride is created with trimmed text`() = runBlocking {
        val repository = FakeRepository()
        val result = CreateGroupRideUseCase(repository)(validRide, nowMillis = now)

        assertEquals(CreateGroupRideUseCase.Result.Created("new-id"), result)
        assertEquals("Sunday kape ride", repository.saved?.title)
    }

    @Test
    fun `ride in the past is rejected`() = runBlocking {
        val result = CreateGroupRideUseCase(FakeRepository())(validRide.copy(startsAtMillis = now - 1), nowMillis = now)
        assertTrue(result is CreateGroupRideUseCase.Result.Invalid)
    }

    @Test
    fun `missing meet-up place is rejected`() = runBlocking {
        val result = CreateGroupRideUseCase(FakeRepository())(validRide.copy(meetUpPlace = " "), nowMillis = now)
        assertTrue(result is CreateGroupRideUseCase.Result.Invalid)
    }
}
