package `in`.satishyadav.vatavaranam

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import `in`.satishyadav.vatavaranam.di.AppContainer
import `in`.satishyadav.vatavaranam.worker.WeatherSyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class VatavaranamApplication : Application(), Configuration.Provider {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var container: AppContainer
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.dayNightScheduler.start(applicationScope)
        if (!WorkManager.isInitialized()) {
            WorkManager.initialize(this, workManagerConfiguration)
        }
        WeatherSyncWorker.schedulePeriodicSync(this)
    }
}
