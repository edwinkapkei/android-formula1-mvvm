package com.edwinkapkei.formula1.data.repository

import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.constructor.ConstructorsResponse
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.driver.DriversResponse
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.ScheduleResponse
import com.edwinkapkei.formula1.data.repository.dataSource.F1LocalDataSource
import com.edwinkapkei.formula1.data.repository.dataSource.F1RemoteDataSource
import com.edwinkapkei.formula1.data.repository.dataSource.StaticDriverImages
import com.edwinkapkei.formula1.data.repository.dataSource.StaticTeamCarImages
import com.edwinkapkei.formula1.domain.repository.MainRepository
import com.edwinkapkei.formula1.utilities.RequestState

class MainRepositoryImpl(
    private val f1RemoteDataSource: F1RemoteDataSource,
    private val f1LocalDataSource: F1LocalDataSource,
) : MainRepository {
    override suspend fun getCurrentSchedule(year: String): RequestState<ScheduleResponse> {
        return RequestState.safeApiCall {
            f1RemoteDataSource.getCurrentSchedule(year)
        }
    }

    override suspend fun getCurrentDrivers(year: String): RequestState<DriversResponse> {
        return RequestState.safeApiCall {
            f1RemoteDataSource.getCurrentDrivers(year)
        }
    }

    override suspend fun getDrivers(year: String): RequestState<DriversResponse> {
        return RequestState.safeApiCall {
            f1RemoteDataSource.getDrivers(year)
        }
    }

    override suspend fun getCurrentConstructors(year: String): RequestState<ConstructorsResponse> {
        return RequestState.safeApiCall {
            f1RemoteDataSource.getCurrentConstructors(year)
        }
    }

    override suspend fun getDriverPhotos(): Map<String, String> {
        return StaticDriverImages.getDriverImages()
    }

    override suspend fun getTeamCarPhotos(year: String): Map<String, String> {
        return StaticTeamCarImages.getTeamCarImages(year)
    }

    override suspend fun getCachedSchedule(year: String): List<Race> {
        return f1LocalDataSource.getCachedSchedule(year)
    }

    override suspend fun saveScheduleToCache(year: String, races: List<Race>) {
        f1LocalDataSource.saveSchedule(year, races)
    }

    override suspend fun getCachedDriverStandings(year: String): List<DriverStanding> {
        return f1LocalDataSource.getCachedDriverStandings(year)
    }

    override suspend fun saveDriverStandingsToCache(year: String, standings: List<DriverStanding>) {
        f1LocalDataSource.saveDriverStandings(year, standings)
    }

    override suspend fun getCachedConstructorStandings(year: String): List<ConstructorStanding> {
        return f1LocalDataSource.getCachedConstructorStandings(year)
    }

    override suspend fun saveConstructorStandingsToCache(
        year: String,
        standings: List<ConstructorStanding>,
    ) {
        f1LocalDataSource.saveConstructorStandings(year, standings)
    }
}
