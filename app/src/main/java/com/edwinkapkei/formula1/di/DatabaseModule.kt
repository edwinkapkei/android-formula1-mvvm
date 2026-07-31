package com.edwinkapkei.formula1.di

import androidx.room.Room
import com.edwinkapkei.formula1.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "formula1.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<AppDatabase>().scheduleDao() }
    single { get<AppDatabase>().driverDao() }
    single { get<AppDatabase>().constructorDao() }
}
