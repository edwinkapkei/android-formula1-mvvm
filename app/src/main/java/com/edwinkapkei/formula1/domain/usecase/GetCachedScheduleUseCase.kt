package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.domain.repository.MainRepository

class GetCachedScheduleUseCase(private val mainRepository: MainRepository) {
    suspend fun execute(year: String): List<Race> {
        return mainRepository.getCachedSchedule(year)
    }
}
