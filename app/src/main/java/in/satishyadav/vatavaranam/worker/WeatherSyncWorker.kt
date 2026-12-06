package `in`.satishyadav.vatavaranam.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import `in`.satishyadav.vatavaranam.VatavaranamApplication
import `in`.satishyadav.vatavaranam.widget.VatavaranamGlanceWidget
import java.util.concurrent.TimeUnit

class WeatherSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? VatavaranamApplication ?: return Result.failure()
        val refreshResult = app.container.refreshWeatherUseCase()
        if (refreshResult.isSuccess) {
            runCatching { VatavaranamGlanceWidget.updateAllWidgets(applicationContext) }
            return Result.success()
        }
        return Result.retry()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "vatavaranam_periodic_weather_sync"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<WeatherSyncWorker>(
                3, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
