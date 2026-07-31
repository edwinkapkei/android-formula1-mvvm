package com.edwinkapkei.formula1.di

import com.edwinkapkei.formula1.data.repository.dataSource.F1LocalDataSource
import com.edwinkapkei.formula1.data.repository.dataSourceImpl.F1LocalDataSourceImpl
import org.koin.dsl.module

val localDataSourceModule = module {
    single<F1LocalDataSource> {
        F1LocalDataSourceImpl(get(), get(), get())
    }
}
