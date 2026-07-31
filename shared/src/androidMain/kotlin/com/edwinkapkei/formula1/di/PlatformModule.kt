package com.edwinkapkei.formula1.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.edwinkapkei.formula1.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("formula1.db")
    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}

val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> { getDatabaseBuilder(androidContext()) }
}
