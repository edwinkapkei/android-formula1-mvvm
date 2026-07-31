package com.edwinkapkei.formula1.domain.repository

import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.constructor.ConstructorsResponse
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.driver.DriversResponse
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.ScheduleResponse
import com.edwinkapkei.formula1.utilities.RequestState

interface MainRepository {
    suspend fun getCurrentSchedule(year: String): RequestState<ScheduleResponse>

    suspend fun getCurrentDrivers(year: String): RequestState<DriversResponse>

    suspend fun getDrivers(year: String): RequestState<DriversResponse>

    suspend fun getCurrentConstructors(year: String): RequestState<ConstructorsResponse>

    suspend fun getDriverPhotos(): Map<String, String>

    suspend fun getTeamCarPhotos(year: String): Map<String, String>

    suspend fun getCachedSchedule(year: String): List<Race>

    suspend fun saveScheduleToCache(year: String, races: List<Race>)

    suspend fun getCachedDriverStandings(year: String): List<DriverStanding>

    suspend fun saveDriverStandingsToCache(year: String, standings: List<DriverStanding>)

    suspend fun getCachedConstructorStandings(year: String): List<ConstructorStanding>

    suspend fun saveConstructorStandingsToCache(year: String, standings: List<ConstructorStanding>)
}
