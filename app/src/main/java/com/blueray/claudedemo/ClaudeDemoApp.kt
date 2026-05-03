package com.blueray.claudedemo

import android.app.Application
import com.blueray.claudedemo.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ClaudeDemoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ClaudeDemoApp)
            modules(appModule)
        }
    }
}
