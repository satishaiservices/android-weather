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
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.domain.model.WeatherSnapshot
import kotlin.math.roundToInt

class VatavaranamWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching {
            val db = VatavaranamDatabase.build(context)
            val cached = db.weatherDao().getCacheOnce()
            cached?.let {
                NetworkClientFactory.json.decodeFromString<WeatherSnapshot>(it.snapshotJson)
            }
        }.getOrNull()

        provideContent {
            GlanceTheme {
                WidgetContent(snapshot = snapshot)
            }
        }
    }

    @Composable
    private fun WidgetContent(snapshot: WeatherSnapshot?) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .clickable(actionStartActivity<MainActivity>())
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (snapshot == null) {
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
                            text = snapshot.locationName,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = snapshot.condition.label,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )
                    }
                    Text(
                        text = "${snapshot.currentTempC.roundToInt()}°",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                val today = snapshot.daily.firstOrNull()
                val summary = if (today != null) {
                    "H:${today.tempMaxC.roundToInt()}°  L:${today.tempMinC.roundToInt()}°  •  Wind ${snapshot.windSpeedKmh.roundToInt()} km/h"
                } else {
                    "Wind ${snapshot.windSpeedKmh.roundToInt()} km/h • Humidity ${snapshot.humidityPercent}%"
                }
                Text(
                    text = summary,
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
