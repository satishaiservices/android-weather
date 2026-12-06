package `in`.satishyadav.vatavaranam.widget

import `in`.satishyadav.vatavaranam.ui.components.weather_icons.WeatherVisualType
import org.junit.Assert.assertTrue
import org.junit.Test

class GlanceWidgetMappingTest {

    @Test
    fun `every WeatherVisualType maps to a valid drawable resource id`() {
        val mappedIds = WeatherVisualType.entries.map { visualType ->
            VatavaranamGlanceWidget.iconForVisualType(visualType)
        }
        assertTrue(mappedIds.all { it != 0 })
        assertTrue(mappedIds.toSet().size == WeatherVisualType.entries.size)
    }
}
