package `in`.satishyadav.vatavaranam.ui.theme

import android.content.Intent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class DayNightSchedulerTest {

    private val istZone = ZoneId.of("Asia/Kolkata")

    @Test
    fun `isDaylight returns true strictly between 06_00 and 17_59`() {
        assertFalse(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 5, 59, 59, 0, istZone)))
        assertTrue(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 6, 0, 0, 0, istZone)))
        assertTrue(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 12, 30, 0, 0, istZone)))
        assertTrue(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 17, 59, 59, 0, istZone)))
        assertFalse(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 18, 0, 0, 0, istZone)))
        assertFalse(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 23, 59, 0, 0, istZone)))
    }

    @Test
    fun `nextBoundaryDelayMillis targets 06_00 and 18_00 boundaries`() {
        val beforeDawn = ZonedDateTime.of(2026, 12, 6, 5, 55, 0, 0, istZone)
        assertEquals(300_000L, DayNightScheduler.nextBoundaryDelayMillis(beforeDawn))

        val beforeDusk = ZonedDateTime.of(2026, 12, 6, 17, 50, 0, 0, istZone)
        assertEquals(600_000L, DayNightScheduler.nextBoundaryDelayMillis(beforeDusk))

        val lateNight = ZonedDateTime.of(2026, 12, 6, 23, 30, 0, 0, istZone)
        assertEquals(23_400_000L, DayNightScheduler.nextBoundaryDelayMillis(lateNight))
    }

    @Test
    fun `resolveIsNight respects AUTO, DAY, and NIGHT overrides`() {
        assertFalse(DayNightScheduler.resolveIsNight(ThemeMode.AUTO, scheduledIsNight = false))
        assertTrue(DayNightScheduler.resolveIsNight(ThemeMode.AUTO, scheduledIsNight = true))
        assertFalse(DayNightScheduler.resolveIsNight(ThemeMode.DAY, scheduledIsNight = true))
        assertTrue(DayNightScheduler.resolveIsNight(ThemeMode.NIGHT, scheduledIsNight = false))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `broadcast receiver updates isNightFlow on time and timezone changes`() = runTest(UnconfinedTestDispatcher()) {
        val context = RuntimeEnvironment.getApplication()
        var simulatedNow = ZonedDateTime.of(2026, 12, 6, 17, 59, 0, 0, istZone)
        val scheduler = DayNightScheduler(context = context, nowProvider = { simulatedNow })

        scheduler.start(backgroundScope)
        assertFalse(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 6, 18, 5, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_TIME_CHANGED))
        assertTrue(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 7, 7, 15, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))
        assertFalse(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 7, 21, 0, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_DATE_CHANGED))
        assertTrue(scheduler.isNightFlow.value)

        scheduler.stop()
    }
}
