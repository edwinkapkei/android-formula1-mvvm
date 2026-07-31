package com.edwinkapkei.formula1.data.repository.dataSource

import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.schedule.Race

interface F1LocalDataSource {
    suspend fun getCachedSchedule(season: String): List<Race>

    suspend fun saveSchedule(season: String, races: List<Race>)

    suspend fun getCachedDriverStandings(season: String): List<DriverStanding>

    suspend fun saveDriverStandings(season: String, standings: List<DriverStanding>)

    suspend fun getCachedConstructorStandings(season: String): List<ConstructorStanding>

    suspend fun saveConstructorStandings(season: String, standings: List<ConstructorStanding>)
}
