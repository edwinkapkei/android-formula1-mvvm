package com.edwinkapkei.formula1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.edwinkapkei.formula1.data.local.entity.constructor.ConstructorStandingEntity

@Dao
interface ConstructorDao {
    @Query(
        "SELECT * FROM constructor_standings WHERE season = :season ORDER BY CAST(position AS INTEGER) ASC"
    )
    suspend fun getForSeason(season: String): List<ConstructorStandingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(standings: List<ConstructorStandingEntity>)

    @Query("DELETE FROM constructor_standings WHERE season = :season")
    suspend fun deleteForSeason(season: String)

    @Transaction
    suspend fun replaceForSeason(season: String, standings: List<ConstructorStandingEntity>) {
        deleteForSeason(season)
        insertAll(standings)
    }
}
