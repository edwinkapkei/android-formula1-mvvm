package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.driver.DriverAndImage
import com.edwinkapkei.formula1.domain.repository.MainRepository

class GetCachedDriversUseCase(
    private val mainRepository: MainRepository,
    private val driverPhotosUseCase: GetCurrentDriverPhotosUseCase,
) {
    suspend fun execute(year: String): List<DriverAndImage> {
        val driverPhotos = driverPhotosUseCase.execute()
        return mainRepository.getCachedDriverStandings(year).toDriverAndImage(driverPhotos)
    }
}
