package dev.deadman.neondeck

import android.app.Application
import dev.deadman.neondeck.data.di.dataModule
import dev.deadman.neondeck.di.appModule
import dev.deadman.neondeck.domain.di.domainModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NeonDeckApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@NeonDeckApplication)
            modules(domainModule, dataModule, appModule)
        }
    }
}
