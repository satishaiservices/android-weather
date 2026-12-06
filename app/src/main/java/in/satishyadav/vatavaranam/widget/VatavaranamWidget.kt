package `in`.satishyadav.vatavaranam.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import `in`.satishyadav.vatavaranam.MainActivity
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.remote.dto.ForecastResponseDto
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.util.UnitConverter
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.ui.components.weather_icons.WmoWeatherMapper
import kotlinx.coroutines.flow.first

private data class WidgetDisplayData(
    val cityName: String,
    val conditionLabel: String,
    val currentTempFormatted: String,
    val summaryLine: String
)

class VatavaranamWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val displayData = runCatching {
            val db = VatavaranamDatabase.build(context)
            val cached = db.weatherCacheDao().getLatestOnce() ?: return@runCatching null
            val location = db.savedLocationDao().getAllOnce()
                .map { it.toDomain() }
                .firstOrNull { it.locationKey == cached.locationKey }
                ?: SavedLocation.DEFAULT_NEW_DELHI
            val forecast = NetworkClientFactory.json.decodeFromString<ForecastResponseDto>(cached.forecastJson)
            val current = forecast.current ?: return@runCatching null
            val unitPrefs = runCatching {
                UnitPreferencesRepository(context).preferencesFlow.first()
            }.getOrDefault(UnitPreferences())

            val highC = forecast.daily?.temperature2mMax?.firstOrNull()
            val lowC = forecast.daily?.temperature2mMin?.firstOrNull()
            val windFormatted = UnitConverter.formatWindSpeed(current.windSpeed10m, unitPrefs.windSpeedUnit)
            val summary = if (highC != null && lowC != null) {
                "H:${UnitConverter.formatTemperature(highC, unitPrefs.temperatureUnit, includeSymbol = false)} " +
                    "L:${UnitConverter.formatTemperature(lowC, unitPrefs.temperatureUnit, includeSymbol = false)} • $windFormatted"
            } else {
                "$windFormatted • Humidity ${current.relativeHumidity2m}%"
            }

            WidgetDisplayData(
                cityName = location.name,
                conditionLabel = WmoWeatherMapper.map(current.weatherCode, current.isDay == 1).label,
                currentTempFormatted = UnitConverter.formatTemperature(
                    current.temperature2m,
                    unitPrefs.temperatureUnit,
                    includeSymbol = false
                ),
                summaryLine = summary
            )
        }.getOrNull()

        provideContent {
            GlanceTheme {
                WidgetContent(data = displayData)
            }
        }
    }

    @Composable
    private fun WidgetContent(data: WidgetDisplayData?) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .clickable(actionStartActivity<MainActivity>())
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (data == null) {
                Text(
                    text = "Vātāvaraṇam",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "Tap to load live Open-Meteo weather",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                )
            } else {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = data.cityName,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = data.conditionLabel,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )
                    }
                    Text(
                        text = data.currentTempFormatted,
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(
                    text = data.summaryLine,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }

    companion object {
        suspend fun updateAllWidgets(context: Context) {
            val manager = GlanceAppWidgetManager(context)
            val widget = VatavaranamWidget()
            manager.getGlanceIds(VatavaranamWidget::class.java).forEach { glanceId ->
                widget.update(context, glanceId)
            }
        }
    }
}

class VatavaranamWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VatavaranamWidget()
}
