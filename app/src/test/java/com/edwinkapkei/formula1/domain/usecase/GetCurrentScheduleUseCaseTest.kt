package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.utilities.RequestState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetCurrentScheduleUseCaseTest {
    private val repository = FakeMainRepository()
    private val useCase = GetCurrentScheduleUseCase(repository)

    @Test
    fun `network success writes result to cache and returns it`() = runTest {
        val races = listOf(sampleRace(round = "1"), sampleRace(round = "2"))
        repository.scheduleResult = RequestState.Success(sampleScheduleResponse(races))

        val result = useCase.execute("2025")

        assertThat(result).isInstanceOf(RequestState.Success::class.java)
        assertThat((result as RequestState.Success).data).isEqualTo(races)
        assertThat(repository.saveScheduleCallCount).isEqualTo(1)
        assertThat(repository.cachedSchedule["2025"]).isEqualTo(races)
    }

    @Test
    fun `network failure falls back to cache when cache is non-empty`() = runTest {
        val cachedRaces = listOf(sampleRace(round = "1"))
        repository.cachedSchedule["2025"] = cachedRaces
        repository.scheduleResult = RequestState.Error(503, "Service unavailable")

        val result = useCase.execute("2025")

        assertThat(result).isInstanceOf(RequestState.Error::class.java)
        val error = result as RequestState.Error
        assertThat(error.data).isEqualTo(cachedRaces)
        assertThat(error.code).isEqualTo(503)
    }

    @Test
    fun `network failure with no cache passes the failure through unchanged`() = runTest {
        repository.scheduleResult = RequestState.Error(503, "Service unavailable")

        val result = useCase.execute("2025")

        assertThat(result).isInstanceOf(RequestState.Error::class.java)
        val error = result as RequestState.Error
        assertThat(error.data).isNull()
        assertThat(error.code).isEqualTo(503)
    }
}
