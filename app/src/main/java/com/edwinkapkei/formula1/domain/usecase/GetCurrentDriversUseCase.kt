package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.driver.DriverAndImage
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.RequestState

class GetCurrentDriversUseCase(
    private val mainRepository: MainRepository,
    private val driverPhotosUseCase: GetCurrentDriverPhotosUseCase
) {
    suspend fun execute(year: String): RequestState<List<DriverAndImage>> {
        val driversResponse = mainRepository.getCurrentDrivers(year)
        val driverList = mutableListOf<DriverAndImage>()
        val driverPhotos = driverPhotosUseCase.execute()
        if (driversResponse is RequestState.Success) {
            val standingsList = driversResponse.data.mRData.standingsTable?.standingsLists ?: emptyList()
            if (standingsList.isNotEmpty()) {
                for (driver in standingsList[0].driverStandings) {
                    driverList.add(DriverAndImage(driver, driverPhotos[driver.driver.driverId] ?: ""))
                }
            } else {
                val fallbackDrivers = mainRepository.getDrivers(year)
                if (fallbackDrivers is RequestState.Success) {
                    val drivers = fallbackDrivers.data.mRData.driverTable?.drivers ?: emptyList()
                    for (driver in drivers) {
                        driverList.add(
                            DriverAndImage(
                                DriverStanding(
                                    constructors = emptyList(),
                                    driver = driver,
                                    points = "0",
                                    position = "0",
                                    positionText = "0",
                                    wins = "0"
                                ),
                                driverPhotos[driver.driverId] ?: ""
                            )
                        )
                    }
                }
            }
        }

        return RequestState.Success(driverList)
    }
}
