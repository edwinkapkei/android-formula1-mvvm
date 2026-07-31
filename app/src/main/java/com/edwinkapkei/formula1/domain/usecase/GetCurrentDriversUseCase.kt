package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.driver.DriverAndImage
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.RequestState

class GetCurrentDriversUseCase(
    private val mainRepository: MainRepository,
    private val driverPhotosUseCase: GetCurrentDriverPhotosUseCase,
) {
    suspend fun execute(year: String): RequestState<List<DriverAndImage>> {
        val driversResponse = mainRepository.getCurrentDrivers(year)
        val driverPhotos = driverPhotosUseCase.execute()

        return when (driversResponse) {
            is RequestState.Success -> {
                val standingsList =
                    driversResponse.data.mRData.standingsTable?.standingsLists ?: emptyList()
                val standings =
                    if (standingsList.isNotEmpty()) {
                        standingsList[0].driverStandings
                    } else {
                        val fallbackDrivers = mainRepository.getDrivers(year)
                        if (fallbackDrivers is RequestState.Success) {
                            val drivers =
                                fallbackDrivers.data.mRData.driverTable?.drivers ?: emptyList()
                            drivers.map { driver ->
                                DriverStanding(
                                    driver = driver,
                                    points = "0",
                                    position = "0",
                                    positionText = "0",
                                )
                            }
                        } else {
                            emptyList()
                        }
                    }
                mainRepository.saveDriverStandingsToCache(year, standings)
                RequestState.Success(standings.toDriverAndImage(driverPhotos))
            }

            is RequestState.Error -> {
                cacheFallbackOrError(
                    year,
                    driverPhotos,
                    driversResponse.code,
                    driversResponse.message,
                )
            }

            is RequestState.Exception -> {
                cacheFallbackOrError(
                    year,
                    driverPhotos,
                    code = 0,
                    message = driversResponse.e.message,
                    exception = driversResponse.e,
                )
            }
        }
    }

    private suspend fun cacheFallbackOrError(
        year: String,
        driverPhotos: Map<String, String>,
        code: Int,
        message: String?,
        exception: Throwable? = null,
    ): RequestState<List<DriverAndImage>> {
        val cached = mainRepository.getCachedDriverStandings(year)
        return when {
            cached.isNotEmpty() ->
                RequestState.Error(code, message, data = cached.toDriverAndImage(driverPhotos))
            exception != null -> RequestState.Exception(exception)
            else -> RequestState.Error(code, message)
        }
    }
}

internal fun List<DriverStanding>.toDriverAndImage(
    driverPhotos: Map<String, String>
): List<DriverAndImage> {
    return map { DriverAndImage(it, driverPhotos[it.driver.driverId] ?: "") }
}
