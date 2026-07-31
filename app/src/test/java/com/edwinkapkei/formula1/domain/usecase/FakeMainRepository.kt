package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.constructor.ConstructorsResponse
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.driver.DriversResponse
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.ScheduleResponse
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.RequestState

/**
 * In-memory [MainRepository] test double. Network responses are configured per-call via the
 * `*Result` fields; the cache side is a plain in-memory map standing in for Room.
 */
class FakeMainRepository : MainRepository {
    var scheduleResult: RequestState<ScheduleResponse> =
        RequestState.Exception(IllegalStateException("not configured"))
    var driversResult: RequestState<DriversResponse> =
        RequestState.Exception(IllegalStateException("not configured"))
    var driversFallbackResult: RequestState<DriversResponse> =
        RequestState.Exception(IllegalStateException("not configured"))
    val constructorsResultByYear = mutableMapOf<String, RequestState<ConstructorsResponse>>()

    val cachedSchedule = mutableMapOf<String, List<Race>>()
    val cachedDriverStandings = mutableMapOf<String, List<DriverStanding>>()
    val cachedConstructorStandings = mutableMapOf<String, List<ConstructorStanding>>()

    var saveScheduleCallCount = 0
    var saveDriverStandingsCallCount = 0
    var saveConstructorStandingsCallCount = 0

    override suspend fun getCurrentSchedule(year: String): RequestState<ScheduleResponse> =
        scheduleResult

    override suspend fun getCurrentDrivers(year: String): RequestState<DriversResponse> =
        driversResult

    override suspend fun getDrivers(year: String): RequestState<DriversResponse> =
        driversFallbackResult

    override suspend fun getCurrentConstructors(year: String): RequestState<ConstructorsResponse> =
        constructorsResultByYear[year] ?: RequestState.Error(0, "no result configured for $year")

    override suspend fun getDriverPhotos(): Map<String, String> = emptyMap()

    override suspend fun getTeamCarPhotos(year: String): Map<String, String> = emptyMap()

    override suspend fun getCachedSchedule(year: String): List<Race> =
        cachedSchedule[year] ?: emptyList()

    override suspend fun saveScheduleToCache(year: String, races: List<Race>) {
        saveScheduleCallCount++
        cachedSchedule[year] = races
    }

    override suspend fun getCachedDriverStandings(year: String): List<DriverStanding> =
        cachedDriverStandings[year] ?: emptyList()

    override suspend fun saveDriverStandingsToCache(year: String, standings: List<DriverStanding>) {
        saveDriverStandingsCallCount++
        cachedDriverStandings[year] = standings
    }

    override suspend fun getCachedConstructorStandings(year: String): List<ConstructorStanding> =
        cachedConstructorStandings[year] ?: emptyList()

    override suspend fun saveConstructorStandingsToCache(
        year: String,
        standings: List<ConstructorStanding>,
    ) {
        saveConstructorStandingsCallCount++
        cachedConstructorStandings[year] = standings
    }
}
