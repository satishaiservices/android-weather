package `in`.satishyadav.vatavaranam.ui.theme

import android.content.Intent
import androidx.compose.ui.graphics.Color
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
class DayNightSchedulerAndThemeTest {

    private val istZone = ZoneId.of("Asia/Kolkata")

    @Test
    fun `isDaylight transitions strictly at 05_59, 06_00, 17_59, and 18_00 boundaries`() {
        assertFalse(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 5, 59, 59, 0, istZone)))
        assertTrue(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 6, 0, 0, 0, istZone)))
        assertTrue(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 17, 59, 59, 0, istZone)))
        assertFalse(DayNightScheduler.isDaylight(ZonedDateTime.of(2026, 12, 6, 18, 0, 0, 0, istZone)))
    }

    @Test
    fun `nextBoundaryDelayMillis computes exact delay to 06_00 and 18_00`() {
        val beforeDawn = ZonedDateTime.of(2026, 12, 6, 5, 59, 0, 0, istZone)
        assertEquals(60_000L, DayNightScheduler.nextBoundaryDelayMillis(beforeDawn))

        val beforeDusk = ZonedDateTime.of(2026, 12, 6, 17, 59, 0, 0, istZone)
        assertEquals(60_000L, DayNightScheduler.nextBoundaryDelayMillis(beforeDusk))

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
    fun `broadcast receiver updates isNightFlow on time, timezone, and date changes`() = runTest(UnconfinedTestDispatcher()) {
        val context = RuntimeEnvironment.getApplication()
        var simulatedNow = ZonedDateTime.of(2026, 12, 6, 17, 59, 0, 0, istZone)
        val scheduler = DayNightScheduler(context = context, nowProvider = { simulatedNow })

        scheduler.start(backgroundScope)
        assertFalse(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 6, 18, 0, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_TIME_CHANGED))
        assertTrue(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 7, 6, 0, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))
        assertFalse(scheduler.isNightFlow.value)

        simulatedNow = ZonedDateTime.of(2026, 12, 7, 20, 0, 0, 0, istZone)
        scheduler.timeChangeReceiver.onReceive(context, Intent(Intent.ACTION_DATE_CHANGED))
        assertTrue(scheduler.isNightFlow.value)

        scheduler.stop()
    }

    @Test
    fun `default theme family is Coffee and all 5 paired theme palettes match exact hex tokens`() {
        assertEquals(ThemeFamily.COFFEE, ThemeFamily.DEFAULT)
        assertEquals(ThemeFamily.COFFEE, ThemeFamily.fromStoredName(null))

        assertPalette(
            ThemeFamily.COFFEE.daylight,
            bg = 0xFFFAF4EE, surface = 0xFFEFE4D8, primary = 0xFF5C341E, onSurface = 0xFF23150D
        )
        assertPalette(
            ThemeFamily.COFFEE.night,
            bg = 0xFF18110D, surface = 0xFF261B14, primary = 0xFFDFB48C, onSurface = 0xFFF4ECE4
        )

        assertPalette(
            ThemeFamily.AQUATIC_BLUE.daylight,
            bg = 0xFFF2F5F8, surface = 0xFFE1E8EF, primary = 0xFF0277BD, onSurface = 0xFF102027
        )
        assertPalette(
            ThemeFamily.AQUATIC_BLUE.night,
            bg = 0xFF0E151B, surface = 0xFF18242E, primary = 0xFF4FC3F7, onSurface = 0xFFE8F1F5
        )

        assertPalette(
            ThemeFamily.LAVENDER.daylight,
            bg = 0xFFF6F3FA, surface = 0xFFEAE2F5, primary = 0xFF6A1B9A, onSurface = 0xFF1E102B
        )
        assertPalette(
            ThemeFamily.LAVENDER.night,
            bg = 0xFF16121E, surface = 0xFF231C30, primary = 0xFFCE93D8, onSurface = 0xFFF2ECF8
        )

        assertPalette(
            ThemeFamily.EMERALD_SAGE.daylight,
            bg = 0xFFF1F6F3, surface = 0xFFE0ECE5, primary = 0xFF1B5E20, onSurface = 0xFF0E2412
        )
        assertPalette(
            ThemeFamily.EMERALD_SAGE.night,
            bg = 0xFF0F1713, surface = 0xFF192720, primary = 0xFF81C784, onSurface = 0xFFE6F2EA
        )

        assertPalette(
            ThemeFamily.CRIMSON_SLATE.daylight,
            bg = 0xFFF7F3F3, surface = 0xFFECE2E3, primary = 0xFF9A1B2E, onSurface = 0xFF261013
        )
        assertPalette(
            ThemeFamily.CRIMSON_SLATE.night,
            bg = 0xFF171112, surface = 0xFF261C1D, primary = 0xFFEF9A9A, onSurface = 0xFFF5EBEB
        )
    }

    private fun assertPalette(
        palette: ThemePaletteColors,
        bg: Long,
        surface: Long,
        primary: Long,
        onSurface: Long
    ) {
        assertEquals(Color(bg), palette.background)
        assertEquals(Color(surface), palette.surface)
        assertEquals(Color(primary), palette.primary)
        assertEquals(Color(onSurface), palette.onSurface)
    }
}
