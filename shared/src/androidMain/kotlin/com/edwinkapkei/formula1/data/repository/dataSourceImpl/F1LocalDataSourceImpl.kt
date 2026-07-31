package com.edwinkapkei.formula1.data.repository.dataSourceImpl

import com.edwinkapkei.formula1.data.local.dao.ConstructorDao
import com.edwinkapkei.formula1.data.local.dao.DriverDao
import com.edwinkapkei.formula1.data.local.dao.ScheduleDao
import com.edwinkapkei.formula1.data.local.entity.constructor.toDomain
import com.edwinkapkei.formula1.data.local.entity.constructor.toEntity
import com.edwinkapkei.formula1.data.local.entity.driver.toDomain
import com.edwinkapkei.formula1.data.local.entity.driver.toEntity
import com.edwinkapkei.formula1.data.local.entity.schedule.toDomain
import com.edwinkapkei.formula1.data.local.entity.schedule.toEntity
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.repository.dataSource.F1LocalDataSource

class F1LocalDataSourceImpl(
    private val scheduleDao: ScheduleDao,
    private val driverDao: DriverDao,
    private val constructorDao: ConstructorDao,
) : F1LocalDataSource {
    override suspend fun getCachedSchedule(season: String): List<Race> {
        return scheduleDao.getForSeason(season).map { it.toDomain() }
    }

    override suspend fun saveSchedule(season: String, races: List<Race>) {
        scheduleDao.replaceForSeason(season, races.map { it.toEntity() })
    }

    override suspend fun getCachedDriverStandings(season: String): List<DriverStanding> {
        return driverDao.getForSeason(season).map { it.toDomain() }
    }

    override suspend fun saveDriverStandings(season: String, standings: List<DriverStanding>) {
        driverDao.replaceForSeason(season, standings.map { it.toEntity(season) })
    }

    override suspend fun getCachedConstructorStandings(season: String): List<ConstructorStanding> {
        return constructorDao.getForSeason(season).map { it.toDomain() }
    }

    override suspend fun saveConstructorStandings(
        season: String,
        standings: List<ConstructorStanding>,
    ) {
        constructorDao.replaceForSeason(season, standings.map { it.toEntity(season) })
    }
}
