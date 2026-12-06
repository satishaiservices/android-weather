package `in`.satishyadav.vatavaranam.ui.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Automatic 06:00 / 18:00 Daylight-Night scheduler backed by a coroutine clock-boundary
 * timer and a system BroadcastReceiver for manual time, timezone, and date changes.
 *
 * - Daylight: 06:00 AM through 05:59:59 PM
 * - Night:    06:00 PM through 05:59:59 AM
 */
class DayNightScheduler(
    private val context: Context,
    private val nowProvider: () -> ZonedDateTime = { ZonedDateTime.now() }
) {
    private val _isNightFlow = MutableStateFlow(!isDaylight(nowProvider()))
    val isNightFlow: StateFlow<Boolean> = _isNightFlow.asStateFlow()

    private val timeChangeSignals = Channel<Unit>(capacity = Channel.CONFLATED)
    private var schedulerJob: Job? = null
    private var isReceiverRegistered = false

    internal val timeChangeReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_DATE_CHANGED -> {
                    onSystemClockChanged()
                }
            }
        }
    }

    /**
     * Starts listening for system time/timezone/date broadcasts and schedules exact
     * wakeups at the next 06:00 or 18:00 boundary inside [scope].
     */
    fun start(scope: CoroutineScope) {
        registerTimeReceiver()
        schedulerJob?.cancel()
        schedulerJob = scope.launch {
            while (isActive) {
                val now = nowProvider()
                _isNightFlow.value = !isDaylight(now)
                val waitMillis = nextBoundaryDelayMillis(now)
                withTimeoutOrNull(waitMillis) {
                    timeChangeSignals.receive()
                }
            }
        }
    }

    fun stop() {
        schedulerJob?.cancel()
        schedulerJob = null
        unregisterTimeReceiver()
    }

    internal fun onSystemClockChanged() {
        _isNightFlow.value = !isDaylight(nowProvider())
        timeChangeSignals.trySend(Unit)
    }

    private fun registerTimeReceiver() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            timeChangeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        isReceiverRegistered = true
    }

    private fun unregisterTimeReceiver() {
        if (!isReceiverRegistered) return
        runCatching { context.unregisterReceiver(timeChangeReceiver) }
        isReceiverRegistered = false
    }

    companion object {
        private val DAYLIGHT_START: LocalTime = LocalTime.of(6, 0)
        private val NIGHT_START: LocalTime = LocalTime.of(18, 0)

        /** Returns true during 06:00 AM – 05:59:59 PM. */
        fun isDaylight(now: ZonedDateTime): Boolean {
            val hour = now.hour
            return hour in 6..17
        }

        /** Computes the exact positive delay in milliseconds until the next 06:00 or 18:00 boundary. */
        fun nextBoundaryDelayMillis(now: ZonedDateTime): Long {
            val nextBoundary = when {
                now.hour < 6 -> now.toLocalDate().atTime(DAYLIGHT_START).atZone(now.zone)
                now.hour < 18 -> now.toLocalDate().atTime(NIGHT_START).atZone(now.zone)
                else -> now.toLocalDate().plusDays(1).atTime(DAYLIGHT_START).atZone(now.zone)
            }
            return Duration.between(now, nextBoundary).toMillis().coerceAtLeast(1L)
        }

        fun resolveIsNight(mode: ThemeMode, scheduledIsNight: Boolean): Boolean = when (mode) {
            ThemeMode.AUTO -> scheduledIsNight
            ThemeMode.DAY -> false
            ThemeMode.NIGHT -> true
        }
    }
}
