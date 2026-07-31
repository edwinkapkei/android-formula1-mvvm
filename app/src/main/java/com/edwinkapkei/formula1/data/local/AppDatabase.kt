package com.edwinkapkei.formula1.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.edwinkapkei.formula1.data.local.dao.ConstructorDao
import com.edwinkapkei.formula1.data.local.dao.DriverDao
import com.edwinkapkei.formula1.data.local.dao.ScheduleDao
import com.edwinkapkei.formula1.data.local.entity.constructor.ConstructorStandingEntity
import com.edwinkapkei.formula1.data.local.entity.driver.DriverStandingEntity
import com.edwinkapkei.formula1.data.local.entity.schedule.RaceEntity

@Database(
    entities = [RaceEntity::class, DriverStandingEntity::class, ConstructorStandingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao

    abstract fun driverDao(): DriverDao

    abstract fun constructorDao(): ConstructorDao
}
