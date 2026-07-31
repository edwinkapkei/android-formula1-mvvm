package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.utilities.CustomDateFormatter
import com.edwinkapkei.formula1.utilities.RequestState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetCurrentConstructorsUseCaseTest {
    private val repository = FakeMainRepository()
    private val useCase =
        GetCurrentConstructorsUseCase(repository, GetCurrentTeamCarPhotosUseCase(repository))
    private val year = CustomDateFormatter.getCurrentYear()

    @Test
    fun `network success writes standings to cache and returns them`() = runTest {
        val standings =
            listOf(sampleConstructorStanding("red_bull"), sampleConstructorStanding("mclaren"))
        repository.constructorsResultByYear[year] =
            RequestState.Success(sampleConstructorsResponse(standings))

        val result = useCase.execute(year)

        assertThat(result).isInstanceOf(RequestState.Success::class.java)
        val teams = (result as RequestState.Success).data
        assertThat(teams.map { it.constructorStanding.constructor.constructorId })
            .containsExactly("red_bull", "mclaren")
        assertThat(repository.saveConstructorStandingsCallCount).isEqualTo(1)
        assertThat(repository.cachedConstructorStandings[year]).isEqualTo(standings)
    }

    @Test
    fun `network failure falls back to cache when cache is non-empty`() = runTest {
        val cached = listOf(sampleConstructorStanding("red_bull"))
        repository.cachedConstructorStandings[year] = cached
        repository.constructorsResultByYear[year] = RequestState.Error(0, "No internet connection")

        val result = useCase.execute(year)

        assertThat(result).isInstanceOf(RequestState.Error::class.java)
        val error = result as RequestState.Error
        assertThat(error.data?.map { it.constructorStanding.constructor.constructorId })
            .containsExactly("red_bull")
    }

    @Test
    fun `network failure with no cache surfaces the failure instead of an empty success`() =
        runTest {
            repository.constructorsResultByYear[year] =
                RequestState.Error(0, "No internet connection")

            val result = useCase.execute(year)

            assertThat(result).isInstanceOf(RequestState.Error::class.java)
            assertThat((result as RequestState.Error).data).isNull()
        }
}
