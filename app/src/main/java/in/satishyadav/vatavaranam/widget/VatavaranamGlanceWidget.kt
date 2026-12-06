package `in`.satishyadav.vatavaranam.widget

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import `in`.satishyadav.vatavaranam.MainActivity
import `in`.satishyadav.vatavaranam.R
import `in`.satishyadav.vatavaranam.VatavaranamApplication
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.remote.dto.AirQualityResponseDto
import `in`.satishyadav.vatavaranam.data.remote.dto.ForecastResponseDto
import `in`.satishyadav.vatavaranam.domain.model.AqiCategory
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.util.UnitConverter
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.ui.components.weather_icons.WeatherVisualType
import `in`.satishyadav.vatavaranam.ui.components.weather_icons.WmoWeatherMapper
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private object CoffeeWidgetPalette {
    val surface = ColorProvider(day = Color(0xFFEFE4D8), night = Color(0xFF261B14))
    val pillBackground = ColorProvider(day = Color(0xFFFAF4EE), night = Color(0xFF18110D))
    val primary = ColorProvider(day = Color(0xFF5C341E), night = Color(0xFFDFB48C))
    val onSurface = ColorProvider(day = Color(0xFF23150D), night = Color(0xFFF4ECE4))
    val onSurfaceVariant = ColorProvider(day = Color(0xFF533E30), night = Color(0xFFCDBBA9))
}

private data class GlanceWidgetState(
    val cityName: String,
    val isCurrentGps: Boolean,
    val conditionLabel: String,
    @DrawableRes val iconResId: Int,
    val currentTempFormatted: String,
    val highLowFormatted: String,
    val usAqiBadge: String?,
    val updatedLabel: String
)

class VatavaranamGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = loadWidgetState(context)
        provideContent {
            WidgetRoot(state = state)
        }
    }

    private suspend fun loadWidgetState(context: Context): GlanceWidgetState? = runCatching {
        val db = VatavaranamDatabase.build(context)
        val locations = db.savedLocationDao().getAllOnce().map { it.toDomain() }
        val primary = locations.firstOrNull() ?: SavedLocation.DEFAULT_NEW_DELHI
        val cached = db.weatherCacheDao().getByLocationKey(primary.locationKey)
            ?: db.weatherCacheDao().getLatestOnce()
            ?: return@runCatching null

        val matchedLocation = locations.firstOrNull { it.locationKey == cached.locationKey } ?: primary
        val forecast = NetworkClientFactory.json.decodeFromString<ForecastResponseDto>(cached.forecastJson)
        val current = forecast.current ?: return@runCatching null
        val airQuality = cached.airQualityJson?.let {
            runCatching {
                NetworkClientFactory.json.decodeFromString<AirQualityResponseDto>(it)
            }.getOrNull()
        }

        val unitPrefs = runCatching {
            UnitPreferencesRepository(context).preferencesFlow.first()
        }.getOrDefault(UnitPreferences())

        val mapped = WmoWeatherMapper.map(current.weatherCode, isDay = current.isDay == 1)
        val highC = forecast.daily?.temperature2mMax?.firstOrNull()
        val lowC = forecast.daily?.temperature2mMin?.firstOrNull()
        val highLow = if (highC != null && lowC != null) {
            "H:${UnitConverter.formatTemperature(highC, unitPrefs.temperatureUnit, includeSymbol = false)} " +
                "L:${UnitConverter.formatTemperature(lowC, unitPrefs.temperatureUnit, includeSymbol = false)}"
        } else {
            "Humidity ${current.relativeHumidity2m}%"
        }

        val usAqi = airQuality?.current?.usAqi
        val aqiBadge = usAqi?.let { aqi ->
            "US AQI $aqi • ${AqiCategory.fromUsAqi(aqi).label}"
        }

        val timeText = runCatching {
            val fmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())
            Instant.ofEpochMilli(cached.updatedAtEpochMillis)
                .atZone(ZoneId.systemDefault())
                .format(fmt)
        }.getOrDefault("--:--")

        GlanceWidgetState(
            cityName = matchedLocation.name,
            isCurrentGps = matchedLocation.isCurrentGps,
            conditionLabel = mapped.label,
            iconResId = iconForVisualType(mapped.visualType),
            currentTempFormatted = UnitConverter.formatTemperature(
                current.temperature2m,
                unitPrefs.temperatureUnit,
                includeSymbol = false
            ),
            highLowFormatted = highLow,
            usAqiBadge = aqiBadge,
            updatedLabel = timeText
        )
    }.getOrNull()

    @Composable
    private fun WidgetRoot(state: GlanceWidgetState?) {
        val size = LocalSize.current
        val isExpanded = size.width >= EXPANDED_SIZE.width && size.height >= EXPANDED_SIZE.height

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(CoffeeWidgetPalette.surface)
                .cornerRadius(22.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (state == null) {
                EmptyWidgetContent()
            } else if (isExpanded) {
                ExpandedWidgetContent(state)
            } else {
                CompactWidgetContent(state)
            }
        }
    }

    @Composable
    private fun EmptyWidgetContent() {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_weather_partly_cloudy_day),
                contentDescription = "Vātāvaraṇam",
                modifier = GlanceModifier.size(34.dp)
            )
            Spacer(modifier = GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Vātāvaraṇam",
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Tap to load live Open-Meteo weather",
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
            RefreshIconButton()
        }
    }

    @Composable
    private fun CompactWidgetContent(state: GlanceWidgetState) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(state.iconResId),
                contentDescription = state.conditionLabel,
                modifier = GlanceModifier.size(32.dp)
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = state.cityName,
                    maxLines = 1,
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = state.conditionLabel,
                    maxLines = 1,
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = state.currentTempFormatted,
                style = TextStyle(
                    color = CoffeeWidgetPalette.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            RefreshIconButton()
        }
    }

    @Composable
    private fun ExpandedWidgetContent(state: GlanceWidgetState) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.isCurrentGps) "${state.cityName} • GPS" else state.cityName,
                    maxLines = 1,
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = state.updatedLabel,
                    style = TextStyle(
                        color = CoffeeWidgetPalette.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                RefreshIconButton()
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(state.iconResId),
                    contentDescription = state.conditionLabel,
                    modifier = GlanceModifier.size(44.dp)
                )
                Spacer(modifier = GlanceModifier.width(10.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = state.conditionLabel,
                        maxLines = 1,
                        style = TextStyle(
                            color = CoffeeWidgetPalette.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = state.highLowFormatted,
                        style = TextStyle(
                            color = CoffeeWidgetPalette.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                }
                Text(
                    text = state.currentTempFormatted,
                    style = TextStyle(
                        color = CoffeeWidgetPalette.primary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (state.usAqiBadge != null) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                Box(
                    modifier = GlanceModifier
                        .background(CoffeeWidgetPalette.pillBackground)
                        .cornerRadius(10.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = state.usAqiBadge,
                        maxLines = 1,
                        style = TextStyle(
                            color = CoffeeWidgetPalette.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }

    @Composable
    private fun RefreshIconButton() {
        Box(
            modifier = GlanceModifier
                .size(28.dp)
                .background(CoffeeWidgetPalette.pillBackground)
                .cornerRadius(14.dp)
                .clickable(actionRunCallback<RefreshWeatherWidgetAction>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = "Refresh weather",
                colorFilter = ColorFilter.tint(CoffeeWidgetPalette.primary),
                modifier = GlanceModifier.size(16.dp)
            )
        }
    }

    companion object {
        private val COMPACT_SIZE = DpSize(120.dp, 56.dp)
        private val EXPANDED_SIZE = DpSize(240.dp, 110.dp)

        @DrawableRes
        fun iconForVisualType(visualType: WeatherVisualType): Int = when (visualType) {
            WeatherVisualType.CLEAR_DAY -> R.drawable.ic_weather_clear_day
            WeatherVisualType.CLEAR_NIGHT -> R.drawable.ic_weather_clear_night
            WeatherVisualType.PARTLY_CLOUDY_DAY -> R.drawable.ic_weather_partly_cloudy_day
            WeatherVisualType.PARTLY_CLOUDY_NIGHT -> R.drawable.ic_weather_partly_cloudy_night
            WeatherVisualType.OVERCAST -> R.drawable.ic_weather_overcast
            WeatherVisualType.FOG -> R.drawable.ic_weather_fog
            WeatherVisualType.DRIZZLE -> R.drawable.ic_weather_drizzle
            WeatherVisualType.RAIN_LIGHT_MODERATE -> R.drawable.ic_weather_rain
            WeatherVisualType.RAIN_HEAVY -> R.drawable.ic_weather_rain_heavy
            WeatherVisualType.SNOW -> R.drawable.ic_weather_snow
            WeatherVisualType.THUNDERSTORM -> R.drawable.ic_weather_thunderstorm
        }

        suspend fun updateAllWidgets(context: Context) {
            val manager = GlanceAppWidgetManager(context)
            val widget = VatavaranamGlanceWidget()
            manager.getGlanceIds(VatavaranamGlanceWidget::class.java).forEach { glanceId ->
                widget.update(context, glanceId)
            }
        }
    }
}

class RefreshWeatherWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? VatavaranamApplication
        if (app != null) {
            runCatching { app.container.refreshWeatherUseCase() }
        }
        VatavaranamGlanceWidget().update(context, glanceId)
    }
}
