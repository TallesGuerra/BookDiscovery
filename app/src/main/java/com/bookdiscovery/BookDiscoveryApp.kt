package com.bookdiscovery

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BookDiscoveryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BookDiscoveryApp)
            modules(appModules)
        }
    }
}
