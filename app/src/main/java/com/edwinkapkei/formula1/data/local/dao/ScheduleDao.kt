package com.edwinkapkei.formula1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.edwinkapkei.formula1.data.local.entity.schedule.RaceEntity

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM races WHERE season = :season ORDER BY CAST(round AS INTEGER) ASC")
    suspend fun getForSeason(season: String): List<RaceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(races: List<RaceEntity>)

    @Query("DELETE FROM races WHERE season = :season")
    suspend fun deleteForSeason(season: String)

    @Transaction
    suspend fun replaceForSeason(season: String, races: List<RaceEntity>) {
        deleteForSeason(season)
        insertAll(races)
    }
}
