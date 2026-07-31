package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.utilities.RequestState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetCurrentDriversUseCaseTest {
    private val repository = FakeMainRepository()
    private val useCase =
        GetCurrentDriversUseCase(repository, GetCurrentDriverPhotosUseCase(repository))

    @Test
    fun `network success writes standings to cache and returns them`() = runTest {
        val standings = listOf(sampleDriverStanding("verstappen"), sampleDriverStanding("norris"))
        repository.driversResult = RequestState.Success(sampleDriversResponse(standings))

        val result = useCase.execute("2025")

        assertThat(result).isInstanceOf(RequestState.Success::class.java)
        val drivers = (result as RequestState.Success).data
        assertThat(drivers.map { it.driverStanding.driver.driverId })
            .containsExactly("verstappen", "norris")
        assertThat(repository.saveDriverStandingsCallCount).isEqualTo(1)
        assertThat(repository.cachedDriverStandings["2025"]).isEqualTo(standings)
    }

    @Test
    fun `network failure falls back to cache when cache is non-empty`() = runTest {
        val cached = listOf(sampleDriverStanding("verstappen"))
        repository.cachedDriverStandings["2025"] = cached
        repository.driversResult = RequestState.Error(0, "No internet connection")

        val result = useCase.execute("2025")

        assertThat(result).isInstanceOf(RequestState.Error::class.java)
        val error = result as RequestState.Error
        assertThat(error.data?.map { it.driverStanding.driver.driverId })
            .containsExactly("verstappen")
    }

    @Test
    fun `network failure with no cache surfaces the failure instead of an empty success`() =
        runTest {
            repository.driversResult = RequestState.Error(0, "No internet connection")

            val result = useCase.execute("2025")

            assertThat(result).isInstanceOf(RequestState.Error::class.java)
            assertThat((result as RequestState.Error).data).isNull()
        }
}
