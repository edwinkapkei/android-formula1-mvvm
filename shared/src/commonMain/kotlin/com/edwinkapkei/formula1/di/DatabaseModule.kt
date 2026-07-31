package com.edwinkapkei.formula1.di

import androidx.room.RoomDatabase
import com.edwinkapkei.formula1.data.local.AppDatabase
import com.edwinkapkei.formula1.data.local.getRoomDatabase
import org.koin.dsl.module

val databaseModule = module {
    single { getRoomDatabase(get<RoomDatabase.Builder<AppDatabase>>()) }
    single { get<AppDatabase>().scheduleDao() }
    single { get<AppDatabase>().driverDao() }
    single { get<AppDatabase>().constructorDao() }
}
