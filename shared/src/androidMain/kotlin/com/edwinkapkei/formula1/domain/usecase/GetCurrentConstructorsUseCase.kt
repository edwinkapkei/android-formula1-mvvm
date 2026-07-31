package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.constructor.ConstructorAndTeamCarImage
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.CustomDateFormatter
import com.edwinkapkei.formula1.utilities.RequestState

class GetCurrentConstructorsUseCase(
    private val mainRepository: MainRepository,
    private val teamCarPhotosUseCase: GetCurrentTeamCarPhotosUseCase,
) {
    suspend fun execute(year: String): RequestState<List<ConstructorAndTeamCarImage>> {
        val teamCarPhotos = teamCarPhotosUseCase.execute(year)
        val constructorResponse = mainRepository.getCurrentConstructors(year)

        return when (constructorResponse) {
            is RequestState.Success -> {
                val standingsList = constructorResponse.data.mRData.standingsTable.standingsLists
                if (standingsList.isNotEmpty()) {
                    val standings = standingsList[0].constructorStandings
                    mainRepository.saveConstructorStandingsToCache(year, standings)
                    RequestState.Success(standings.toConstructorAndTeamCarImage(teamCarPhotos))
                } else {
                    requestPreviousYear()
                }
            }

            is RequestState.Error -> {
                cacheFallbackOrError(
                    year,
                    teamCarPhotos,
                    constructorResponse.code,
                    constructorResponse.message,
                )
            }

            is RequestState.Exception -> {
                cacheFallbackOrError(
                    year,
                    teamCarPhotos,
                    code = 0,
                    message = constructorResponse.e.message,
                    exception = constructorResponse.e,
                )
            }
        }
    }

    private suspend fun requestPreviousYear(): RequestState<List<ConstructorAndTeamCarImage>> {
        val previousYear = CustomDateFormatter.getPreviousYear()
        val teamCarPhotos = teamCarPhotosUseCase.execute(previousYear)
        val constructorResponse = mainRepository.getCurrentConstructors(previousYear)

        return when (constructorResponse) {
            is RequestState.Success -> {
                val standingsList = constructorResponse.data.mRData.standingsTable.standingsLists
                val standings =
                    if (standingsList.isNotEmpty()) standingsList[0].constructorStandings
                    else emptyList()
                RequestState.Success(standings.toConstructorAndTeamCarImage(teamCarPhotos))
            }

            is RequestState.Error -> {
                cacheFallbackOrError(
                    previousYear,
                    teamCarPhotos,
                    constructorResponse.code,
                    constructorResponse.message,
                )
            }

            is RequestState.Exception -> {
                cacheFallbackOrError(
                    previousYear,
                    teamCarPhotos,
                    code = 0,
                    message = constructorResponse.e.message,
                    exception = constructorResponse.e,
                )
            }
        }
    }

    private suspend fun cacheFallbackOrError(
        year: String,
        teamCarPhotos: Map<String, String>,
        code: Int,
        message: String?,
        exception: Throwable? = null,
    ): RequestState<List<ConstructorAndTeamCarImage>> {
        val cached = mainRepository.getCachedConstructorStandings(year)
        return when {
            cached.isNotEmpty() ->
                RequestState.Error(
                    code,
                    message,
                    data = cached.toConstructorAndTeamCarImage(teamCarPhotos),
                )
            exception != null -> RequestState.Exception(exception)
            else -> RequestState.Error(code, message)
        }
    }
}

internal fun List<ConstructorStanding>.toConstructorAndTeamCarImage(
    teamCarPhotos: Map<String, String>
): List<ConstructorAndTeamCarImage> {
    return map { ConstructorAndTeamCarImage(it, teamCarPhotos[it.constructor.constructorId] ?: "") }
}
