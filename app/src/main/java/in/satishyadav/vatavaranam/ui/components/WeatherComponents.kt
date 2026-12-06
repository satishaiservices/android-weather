package `in`.satishyadav.vatavaranam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.satishyadav.vatavaranam.domain.model.AirQualityInfo
import `in`.satishyadav.vatavaranam.domain.model.DailyForecast
import `in`.satishyadav.vatavaranam.domain.model.HourlyForecast
import `in`.satishyadav.vatavaranam.domain.model.WeatherCondition
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.UnitConverter
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

fun WeatherCondition.toIcon(isDay: Boolean = true): ImageVector = when (this) {
    WeatherCondition.CLEAR_SKY,
    WeatherCondition.MAINLY_CLEAR -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.WbTwilight
    WeatherCondition.OVERCAST,
    WeatherCondition.FOG -> Icons.Rounded.Cloud
    WeatherCondition.DRIZZLE,
    WeatherCondition.RAIN,
    WeatherCondition.RAIN_SHOWERS,
    WeatherCondition.FREEZING_RAIN -> Icons.Rounded.Grain
    WeatherCondition.SNOW -> Icons.Rounded.AcUnit
    WeatherCondition.THUNDERSTORM -> Icons.Rounded.Thunderstorm
    WeatherCondition.UNKNOWN -> Icons.Rounded.Cloud
}

private fun formatLastUpdated(epochMillis: Long): String = runCatching {
    val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(formatter)
}.getOrDefault("--:--")

@Composable
fun HeroWeatherCard(
    report: WeatherReport,
    unitPreferences: UnitPreferences
) {
    val today = report.daily.firstOrNull()
    val current = report.current
    val flag = report.location.flagEmoji
    val titleText = if (flag.isNotBlank()) "$flag ${report.location.name}" else report.location.name

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (report.location.subtitle.isNotBlank()) {
                        Text(
                            text = report.location.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    val cacheLabel = if (report.isFromCache) "Offline cache • " else ""
                    Text(
                        text = "${cacheLabel}Last updated ${formatLastUpdated(report.updatedAtEpochMillis)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = current.condition.toIcon(current.isDay),
                    contentDescription = current.condition.label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = UnitConverter.formatTemperature(
                        current.temperatureC,
                        unitPreferences.temperatureUnit,
                        includeSymbol = false
                    ),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                    Text(
                        text = current.condition.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val feelsLike = UnitConverter.formatTemperature(
                        current.apparentTemperatureC,
                        unitPreferences.temperatureUnit
                    )
                    Text(
                        text = buildString {
                            append("Feels like $feelsLike")
                            if (today != null) {
                                val hi = UnitConverter.formatTemperature(
                                    today.tempMaxC,
                                    unitPreferences.temperatureUnit,
                                    includeSymbol = false
                                )
                                val lo = UnitConverter.formatTemperature(
                                    today.tempMinC,
                                    unitPreferences.temperatureUnit,
                                    includeSymbol = false
                                )
                                append("  •  H:$hi L:$lo")
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun HourlyForecastStrip(
    hourly: List<HourlyForecast>,
    unitPreferences: UnitPreferences
) {
    if (hourly.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Hourly Outlook",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(hourly) { item ->
                val hourLabel = item.time.substringAfter("T", item.time).take(5)
                val condition = WeatherCondition.fromWmoCode(item.weatherCode)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = hourLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = condition.toIcon(item.isDay),
                            contentDescription = condition.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = UnitConverter.formatTemperature(
                                item.temperatureC,
                                unitPreferences.temperatureUnit,
                                includeSymbol = false
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.precipitationProbabilityPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AtmosphericMetricsGrid(
    report: WeatherReport,
    unitPreferences: UnitPreferences
) {
    val current = report.current
    val uv = report.hourly.firstOrNull()?.uvIndex ?: report.daily.firstOrNull()?.uvIndexMax ?: 0.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Atmospheric Conditions",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                icon = Icons.Rounded.WaterDrop,
                label = "Humidity",
                value = "${current.relativeHumidityPercent}%",
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                icon = Icons.Rounded.Air,
                label = "Wind",
                value = UnitConverter.formatWindSpeed(
                    current.windSpeedKmh,
                    unitPreferences.windSpeedUnit
                ),
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                icon = Icons.Rounded.Thermostat,
                label = "UV Index",
                value = String.format(Locale.US, "%.1f", uv),
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                icon = Icons.Rounded.Compress,
                label = "Pressure",
                value = UnitConverter.formatPressure(
                    current.surfacePressureHpa,
                    unitPreferences.pressureUnit
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AirQualityCard(airQuality: AirQualityInfo?) {
    if (airQuality == null) return
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Air Quality (US AQI ${airQuality.usAqi})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = airQuality.category.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = String.format(
                    Locale.US,
                    "PM2.5: %.1f µg/m³  •  PM10: %.1f µg/m³  •  O₃: %.1f µg/m³",
                    airQuality.pm25,
                    airQuality.pm10,
                    airQuality.ozone
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun DailyForecastCard(
    daily: List<DailyForecast>,
    unitPreferences: UnitPreferences
) {
    if (daily.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "7-Day Forecast",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                daily.forEachIndexed { index, item ->
                    val dayName = if (index == 0) {
                        "Today"
                    } else {
                        runCatching {
                            LocalDate.parse(item.date)
                                .dayOfWeek
                                .getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        }.getOrDefault(item.date)
                    }
                    val condition = WeatherCondition.fromWmoCode(item.weatherCode)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.width(72.dp)
                        )
                        Icon(
                            imageVector = condition.toIcon(),
                            contentDescription = condition.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${item.precipitationProbabilityMaxPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.width(42.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        val lo = UnitConverter.formatTemperature(
                            item.tempMinC,
                            unitPreferences.temperatureUnit,
                            includeSymbol = false
                        )
                        val hi = UnitConverter.formatTemperature(
                            item.tempMaxC,
                            unitPreferences.temperatureUnit,
                            includeSymbol = false
                        )
                        Text(
                            text = "$lo / $hi",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UnitSettingsDialog(
    unitPreferences: UnitPreferences,
    onSelectTemperatureUnit: (TemperatureUnit) -> Unit,
    onSelectWindSpeedUnit: (WindSpeedUnit) -> Unit,
    onSelectPressureUnit: (PressureUnit) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Measurement Units") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Temperature", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TemperatureUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = unit == unitPreferences.temperatureUnit,
                            onClick = { onSelectTemperatureUnit(unit) },
                            label = { Text(unit.symbol) }
                        )
                    }
                }
                Text("Wind Speed", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindSpeedUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = unit == unitPreferences.windSpeedUnit,
                            onClick = { onSelectWindSpeedUnit(unit) },
                            label = { Text(unit.symbol) }
                        )
                    }
                }
                Text("Barometric Pressure", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressureUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = unit == unitPreferences.pressureUnit,
                            onClick = { onSelectPressureUnit(unit) },
                            label = { Text(unit.symbol) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
