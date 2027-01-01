package org.override.squeeze

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.override.squeeze.di.appModules
import org.override.squeeze.feature.optimize.work.AutoOptimizeScheduler
import org.override.squeeze.feature.settings.domain.usecase.ObserveSettings

class OverrideSqueezeApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@OverrideSqueezeApplication)
            modules(appModules)
        }
        applicationScope.launch {
            GlobalContext.get().get<ObserveSettings>()().collect { settings ->
                if (settings.autoOptimize) {
                    AutoOptimizeScheduler.schedule(this@OverrideSqueezeApplication)
                } else {
                    AutoOptimizeScheduler.cancel(this@OverrideSqueezeApplication)
                }
            }
        }
    }
}
