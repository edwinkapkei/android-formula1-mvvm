package com.edwinkapkei.formula1.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.edwinkapkei.formula1.data.local.dao.ConstructorDao
import com.edwinkapkei.formula1.data.local.dao.DriverDao
import com.edwinkapkei.formula1.data.local.dao.ScheduleDao
import com.edwinkapkei.formula1.data.local.entity.constructor.ConstructorStandingEntity
import com.edwinkapkei.formula1.data.local.entity.driver.DriverStandingEntity
import com.edwinkapkei.formula1.data.local.entity.schedule.RaceEntity
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [RaceEntity::class, DriverStandingEntity::class, ConstructorStandingEntity::class],
    version = 1,
    exportSchema = false,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao

    abstract fun driverDao(): DriverDao

    abstract fun constructorDao(): ConstructorDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Default)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
}
