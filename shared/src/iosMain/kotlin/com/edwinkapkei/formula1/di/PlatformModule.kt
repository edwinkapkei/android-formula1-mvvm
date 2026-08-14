package com.edwinkapkei.formula1.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.edwinkapkei.formula1.data.local.AppDatabase
import com.edwinkapkei.formula1.utilities.AppLogger
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
private fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val documentDirectory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
    val dbFilePath = requireNotNull(documentDirectory?.path) + "/formula1.db"
    return Room.databaseBuilder<AppDatabase>(name = dbFilePath)
}

val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> { getDatabaseBuilder() }
}

/**
 * iOS counterpart to `MyApp.onCreate()` on Android. Call once at app launch, from `IOSApp.init()`
 * in iosApp/iosApp/iOSApp.swift — it is exported to Swift as `PlatformModuleKt.doInitKoinIos()`
 * (Kotlin/Native prefixes `init*` names with `do`).
 */
@OptIn(ExperimentalNativeApi::class)
fun initKoinIos() {
    AppLogger.init(Platform.isDebugBinary)

    initKoin(platformModule)
}
