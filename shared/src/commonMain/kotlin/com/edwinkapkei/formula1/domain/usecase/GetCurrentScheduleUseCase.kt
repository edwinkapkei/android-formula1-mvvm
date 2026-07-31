package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.RequestState

class GetCurrentScheduleUseCase(private val mainRepository: MainRepository) {
    suspend fun execute(year: String): RequestState<List<Race>> {
        return when (val response = mainRepository.getCurrentSchedule(year)) {
            is RequestState.Success -> {
                val races = response.data.mRData.raceTable.races
                mainRepository.saveScheduleToCache(year, races)
                RequestState.Success(races)
            }

            is RequestState.Error -> {
                cacheFallbackOrError(year, response.code, response.message)
            }

            is RequestState.Exception -> {
                cacheFallbackOrError(
                    year,
                    code = 0,
                    message = response.e.message,
                    exception = response.e,
                )
            }
        }
    }

    private suspend fun cacheFallbackOrError(
        year: String,
        code: Int,
        message: String?,
        exception: Throwable? = null,
    ): RequestState<List<Race>> {
        val cached = mainRepository.getCachedSchedule(year)
        return when {
            cached.isNotEmpty() -> RequestState.Error(code, message, data = cached)
            exception != null -> RequestState.Exception(exception)
            else -> RequestState.Error(code, message)
        }
    }
}
