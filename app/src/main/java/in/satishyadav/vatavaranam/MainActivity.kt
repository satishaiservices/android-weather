package `in`.satishyadav.vatavaranam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.satishyadav.vatavaranam.ui.navigation.VatavaranamNavHost
import `in`.satishyadav.vatavaranam.ui.theme.DayNightScheduler
import `in`.satishyadav.vatavaranam.ui.theme.ThemePreferences
import `in`.satishyadav.vatavaranam.ui.theme.VatavaranamTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as VatavaranamApplication).container

        setContent {
            val scope = rememberCoroutineScope()
            val themePrefs by container.themePreferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = ThemePreferences())
            val scheduledIsNight by container.dayNightScheduler.isNightFlow
                .collectAsStateWithLifecycle()

            val effectiveIsNight = DayNightScheduler.resolveIsNight(
                mode = themePrefs.mode,
                scheduledIsNight = scheduledIsNight
            )

            VatavaranamTheme(
                family = themePrefs.family,
                mode = themePrefs.mode,
                isNight = effectiveIsNight
            ) {
                VatavaranamNavHost(
                    container = container,
                    scheduledIsNight = scheduledIsNight,
                    onSelectThemeFamily = { family ->
                        scope.launch {
                            container.themePreferencesRepository.setThemeFamily(family)
                        }
                    },
                    onSelectThemeMode = { mode ->
                        scope.launch {
                            container.themePreferencesRepository.setThemeMode(mode)
                        }
                    }
                )
            }
        }
    }
}
