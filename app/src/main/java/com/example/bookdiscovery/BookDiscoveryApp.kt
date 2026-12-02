package com.example.bookdiscovery

import android.app.Application
import com.example.bookdiscovery.di.appModules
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
