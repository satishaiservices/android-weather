package `in`.satishyadav.vatavaranam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.satishyadav.vatavaranam.domain.model.AirQualityInfo
import `in`.satishyadav.vatavaranam.domain.model.AqiCategory
import `in`.satishyadav.vatavaranam.domain.model.DailyForecast
import `in`.satishyadav.vatavaranam.domain.model.HourlyForecast
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.util.UnitConverter
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import `in`.satishyadav.vatavaranam.ui.components.weather_icons.AnimatedWeatherIcon
import `in`.satishyadav.vatavaranam.ui.components.weather_icons.WmoWeatherMapper
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun formatTimestamp(epochMillis: Long): String = runCatching {
    val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(formatter)
}.getOrDefault("--:--")

@Composable
fun OfflineStaleBanner(
    updatedAtEpochMillis: Long,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Cached weather • Last updated ${formatTimestamp(updatedAtEpochMillis)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun HeroWeatherCard(
    report: WeatherReport,
    unitPreferences: UnitPreferences
) {
    val today = report.daily.firstOrNull()
    val current = report.current
    val mapped = WmoWeatherMapper.map(current.weatherCode, current.isDay)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = UnitConverter.formatTemperature(
                            current.temperatureC,
                            unitPreferences.temperatureUnit,
                            includeSymbol = false
                        ),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mapped.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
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
                                append("  •  H:$hi  L:$lo")
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedWeatherIcon(
                    weatherCode = current.weatherCode,
                    isDay = current.isDay,
                    modifier = Modifier.size(96.dp),
                    animate = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Last updated ${formatTimestamp(report.updatedAtEpochMillis)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
            text = "24-Hour Forecast",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            itemsIndexed(hourly) { index, item ->
                val hourLabel = if (index == 0) {
                    "Now"
                } else {
                    item.time.substringAfter("T", item.time).take(5)
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier
                            .width(72.dp)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = hourLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedWeatherIcon(
                            weatherCode = item.weatherCode,
                            isDay = item.isDay,
                            modifier = Modifier.size(32.dp),
                            animate = false
                        )
                        if (item.precipitationProbabilityPercent > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${item.precipitationProbabilityPercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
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
                    }
                }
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
    val weekMin = daily.minOf { it.tempMinC }
    val weekMax = daily.maxOf { it.tempMaxC }
    val totalSpan = (weekMax - weekMin).coerceAtLeast(1.0)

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
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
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

                    val startFraction = ((item.tempMinC - weekMin) / totalSpan).toFloat().coerceIn(0f, 1f)
                    val endFraction = ((item.tempMaxC - weekMin) / totalSpan).toFloat().coerceIn(startFraction, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.width(56.dp)
                        )
                        AnimatedWeatherIcon(
                            weatherCode = item.weatherCode,
                            isDay = true,
                            modifier = Modifier.size(32.dp),
                            animate = false
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (item.precipitationProbabilityMaxPercent > 0) {
                                "${item.precipitationProbabilityMaxPercent}%"
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.width(34.dp)
                        )
                        Text(
                            text = UnitConverter.formatTemperature(
                                item.tempMinC,
                                unitPreferences.temperatureUnit,
                                includeSymbol = false
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(34.dp)
                        )
                        TemperatureRangeBar(
                            startFraction = startFraction,
                            endFraction = endFraction,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        )
                        Text(
                            text = UnitConverter.formatTemperature(
                                item.tempMaxC,
                                unitPreferences.temperatureUnit,
                                includeSymbol = false
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemperatureRangeBar(
    startFraction: Float,
    endFraction: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    BoxWithConstraints(
        modifier = modifier
            .height(6.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        val barWidth = maxWidth
        val spanFraction = (endFraction - startFraction).coerceAtLeast(0.08f)
        Box(
            modifier = Modifier
                .offset(x = barWidth * startFraction)
                .width(barWidth * spanFraction)
                .height(6.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF4FC3F7),
                            Color(0xFFFFB74D),
                            Color(0xFFFF7043)
                        )
                    )
                )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AirQualityCard(airQuality: AirQualityInfo?) {
    if (airQuality == null) return

    val categoryColor = when (airQuality.category) {
        AqiCategory.GOOD -> Color(0xFF2E7D32)
        AqiCategory.MODERATE -> Color(0xFFF9A825)
        AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS -> Color(0xFFEF6C00)
        AqiCategory.UNHEALTHY -> Color(0xFFC62828)
        AqiCategory.VERY_UNHEALTHY -> Color(0xFF6A1B9A)
        AqiCategory.HAZARDOUS -> Color(0xFF880E4F)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = "Air Quality Index",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = categoryColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = airQuality.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = categoryColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AqiBadgeTile(
                    label = "US AQI",
                    value = airQuality.usAqi.toString(),
                    accent = categoryColor,
                    modifier = Modifier.weight(1f)
                )
                AqiBadgeTile(
                    label = "European AQI",
                    value = airQuality.europeanAqi.toString(),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PollutantChip("PM2.5", String.format(Locale.US, "%.1f", airQuality.pm25))
                PollutantChip("PM10", String.format(Locale.US, "%.1f", airQuality.pm10))
                PollutantChip("O₃", String.format(Locale.US, "%.1f", airQuality.ozone))
                PollutantChip("NO₂", String.format(Locale.US, "%.1f", airQuality.nitrogenDioxide))
                PollutantChip("SO₂", String.format(Locale.US, "%.1f", airQuality.sulphurDioxide))
                PollutantChip("CO", String.format(Locale.US, "%.0f", airQuality.carbonMonoxide))
            }
        }
    }
}

@Composable
private fun AqiBadgeTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun PollutantChip(name: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun degreesToCardinal(degrees: Int): String {
    val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = (((degrees % 360) + 360) % 360 / 45.0).roundToInt() % 8
    return directions[index]
}

private fun uvRiskLabel(uv: Double): String = when {
    uv < 3.0 -> "Low"
    uv < 6.0 -> "Moderate"
    uv < 8.0 -> "High"
    uv < 11.0 -> "Very High"
    else -> "Extreme"
}

private fun formatSunTime(isoTime: String): String {
    val hhmm = isoTime.substringAfter("T", "")
    return if (hhmm.length >= 5) hhmm.take(5) else "--:--"
}

private fun computeSolarProgress(
    currentIso: String,
    sunriseIso: String,
    sunsetIso: String
): Float {
    return runCatching {
        val now = LocalDateTime.parse(currentIso)
        val sunrise = LocalDateTime.parse(sunriseIso)
        val sunset = LocalDateTime.parse(sunsetIso)
        val total = Duration.between(sunrise, sunset).toMinutes().toFloat().coerceAtLeast(1f)
        val elapsed = Duration.between(sunrise, now).toMinutes().toFloat()
        (elapsed / total).coerceIn(0f, 1f)
    }.getOrDefault(0.5f)
}

@Composable
fun AtmosphericMetricsGrid(
    report: WeatherReport,
    unitPreferences: UnitPreferences
) {
    val current = report.current
    val firstHour = report.hourly.firstOrNull()
    val today = report.daily.firstOrNull()

    val uv = firstHour?.uvIndex ?: today?.uvIndexMax ?: 0.0
    val visibilityMeters = firstHour?.visibilityMeters ?: 10_000.0
    val dewPointC = current.temperatureC - ((100.0 - current.relativeHumidityPercent) / 5.0)
    val humidityFeel = when {
        current.relativeHumidityPercent < 30 -> "Dry air"
        current.relativeHumidityPercent <= 60 -> "Comfortable"
        current.relativeHumidityPercent <= 75 -> "Humid"
        else -> "Very humid"
    }

    val visibilityText = when (unitPreferences.windSpeedUnit) {
        WindSpeedUnit.KMH -> String.format(Locale.US, "%.1f km", visibilityMeters / 1000.0)
        WindSpeedUnit.MPH -> String.format(Locale.US, "%.1f mi", visibilityMeters / 1609.34)
    }
    val visibilitySubtitle = when {
        visibilityMeters >= 10_000 -> "Crystal clear"
        visibilityMeters >= 5_000 -> "Good visibility"
        else -> "Reduced visibility"
    }

    val pressureHpa = current.pressureMslHpa
    val pressureContext = when {
        pressureHpa < 1006.0 -> "Low pressure"
        pressureHpa <= 1020.0 -> "Steady / Normal"
        else -> "High pressure"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Atmospheric Metrics",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Row 1: Wind + Humidity
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard(
                icon = Icons.Rounded.Air,
                title = "Wind",
                primaryValue = UnitConverter.formatWindSpeed(
                    current.windSpeedKmh,
                    unitPreferences.windSpeedUnit
                ),
                subtitle = "${degreesToCardinal(current.windDirectionDegrees)} • Gusts ${
                    UnitConverter.formatWindSpeed(current.windGustsKmh, unitPreferences.windSpeedUnit)
                }",
                trailingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = "Wind direction ${current.windDirectionDegrees}°",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                rotationZ = current.windDirectionDegrees.toFloat()
                            }
                    )
                },
                modifier = Modifier.weight(1f)
            )

            DashboardMetricCard(
                icon = Icons.Rounded.WaterDrop,
                title = "Humidity",
                primaryValue = "${current.relativeHumidityPercent}%",
                subtitle = "$humidityFeel • Dew ${
                    UnitConverter.formatTemperature(dewPointC, unitPreferences.temperatureUnit)
                }",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: UV Index + Pressure
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard(
                icon = Icons.Rounded.WbSunny,
                title = "UV Index",
                primaryValue = String.format(Locale.US, "%.1f", uv),
                subtitle = uvRiskLabel(uv),
                bottomContent = {
                    UvRiskLevelBar(uvIndex = uv)
                },
                modifier = Modifier.weight(1f)
            )

            DashboardMetricCard(
                icon = Icons.Rounded.Compress,
                title = "Pressure",
                primaryValue = UnitConverter.formatPressure(
                    pressureHpa,
                    unitPreferences.pressureUnit
                ),
                subtitle = pressureContext,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: Visibility + Sunrise/Sunset Solar Arc
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard(
                icon = Icons.Rounded.Visibility,
                title = "Visibility",
                primaryValue = visibilityText,
                subtitle = visibilitySubtitle,
                modifier = Modifier.weight(1f)
            )

            SunriseSunsetArcCard(
                sunriseIso = today?.sunrise.orEmpty(),
                sunsetIso = today?.sunset.orEmpty(),
                currentIso = current.time,
                isDay = current.isDay,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DashboardMetricCard(
    icon: ImageVector,
    title: String,
    primaryValue: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                trailingContent?.invoke()
            }
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            bottomContent?.invoke()
        }
    }
}

@Composable
private fun UvRiskLevelBar(uvIndex: Double) {
    val progress = (uvIndex / 11.0).toFloat().coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .height(6.dp)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF4CAF50),
                        Color(0xFFFFEB3B),
                        Color(0xFFFF9800),
                        Color(0xFFF44336),
                        Color(0xFF9C27B0)
                    )
                )
            )
    ) {
        val markerOffset = (maxWidth - 8.dp) * progress
        Box(
            modifier = Modifier
                .offset(x = markerOffset)
                .size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface)
        )
    }
}

@Composable
private fun SunriseSunsetArcCard(
    sunriseIso: String,
    sunsetIso: String,
    currentIso: String,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = computeSolarProgress(currentIso, sunriseIso, sunsetIso)
    val arcTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val arcProgressColor = Color(0xFFFFB300)
    val horizonColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = "Solar arc",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sun Path",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                val padX = 10.dp.toPx()
                val arcRadius = ((size.width - padX * 2f) / 2f).coerceAtMost(size.height * 0.78f)
                val centerX = size.width * 0.5f
                val horizonY = size.height * 0.84f
                val arcRect = Size(arcRadius * 2f, arcRadius * 2f)
                val arcTopLeft = Offset(centerX - arcRadius, horizonY - arcRadius)

                drawLine(
                    color = horizonColor,
                    start = Offset(padX * 0.5f, horizonY),
                    end = Offset(size.width - padX * 0.5f, horizonY),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                drawArc(
                    color = arcTrackColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRect,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )

                val sweep = if (isDay) 180f * progress else 180f
                drawArc(
                    color = if (isDay) arcProgressColor else arcTrackColor,
                    startAngle = 180f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRect,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                if (isDay) {
                    val angleRad = PI * (1.0 - progress.toDouble())
                    val sunX = centerX + (cos(angleRad) * arcRadius).toFloat()
                    val sunY = horizonY - (sin(angleRad) * arcRadius).toFloat()
                    drawCircle(
                        color = arcProgressColor.copy(alpha = 0.28f),
                        radius = 9.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = 5.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "↑ ${formatSunTime(sunriseIso)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "↓ ${formatSunTime(sunsetIso)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
