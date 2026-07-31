package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.constructor.ConstructorAndTeamCarImage
import com.edwinkapkei.formula1.data.model.constructor.toConstructorAndTeamCarImage
import com.edwinkapkei.formula1.domain.repository.MainRepository

class GetCachedConstructorsUseCase(
    private val mainRepository: MainRepository,
    private val teamCarPhotosUseCase: GetCurrentTeamCarPhotosUseCase,
) {
    suspend fun execute(year: String): List<ConstructorAndTeamCarImage> {
        val teamCarPhotos = teamCarPhotosUseCase.execute(year)
        return mainRepository
            .getCachedConstructorStandings(year)
            .toConstructorAndTeamCarImage(teamCarPhotos)
    }
}
