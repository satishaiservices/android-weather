package `in`.satishyadav.vatavaranam

import android.app.Application
import `in`.satishyadav.vatavaranam.data.worker.WeatherSyncWorker
import `in`.satishyadav.vatavaranam.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class VatavaranamApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.dayNightScheduler.start(applicationScope)
        WeatherSyncWorker.schedulePeriodicSync(this)
    }
}
