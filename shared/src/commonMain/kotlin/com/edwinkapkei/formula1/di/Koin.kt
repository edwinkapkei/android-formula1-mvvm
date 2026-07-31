package com.edwinkapkei.formula1.di

import com.edwinkapkei.formula1.views.viewmodel.driversViewModelModule
import com.edwinkapkei.formula1.views.viewmodel.scheduleViewModelModule
import com.edwinkapkei.formula1.views.viewmodel.teamsViewModelModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

fun initKoin(platformModule: Module, config: KoinAppDeclaration = {}) {
    startKoin {
        config()
        modules(
            platformModule,
            networkModule,
            remoteDataSourceModule,
            databaseModule,
            localDataSourceModule,
            repositoryModule,
            useCaseModule,
            scheduleViewModelModule,
            driversViewModelModule,
            teamsViewModelModule,
        )
    }
}
