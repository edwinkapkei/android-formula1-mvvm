package com.edwinkapkei.formula1

import android.app.Application
import com.edwinkapkei.formula1.di.initKoin
import com.edwinkapkei.formula1.di.platformModule
import com.edwinkapkei.formula1.utilities.AppLogger
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        AppLogger.init(BuildConfig.DEBUG)

        initKoin(platformModule) {
            androidLogger()
            androidContext(this@MyApp)
        }
    }
}
