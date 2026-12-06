package `in`.satishyadav.vatavaranam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit

@OptIn(ExperimentalMaterial3Api::class)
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
        icon = {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Measurement Units",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                UnitToggleSection(
                    title = "Temperature",
                    options = TemperatureUnit.entries,
                    selected = unitPreferences.temperatureUnit,
                    labelFor = { it.symbol },
                    onSelect = onSelectTemperatureUnit
                )

                UnitToggleSection(
                    title = "Wind Speed",
                    options = WindSpeedUnit.entries,
                    selected = unitPreferences.windSpeedUnit,
                    labelFor = { it.symbol },
                    onSelect = onSelectWindSpeedUnit
                )

                UnitToggleSection(
                    title = "Barometric Pressure",
                    options = PressureUnit.entries,
                    selected = unitPreferences.pressureUnit,
                    labelFor = { it.symbol },
                    onSelect = onSelectPressureUnit
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> UnitToggleSection(
    title: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    label = { Text(labelFor(option)) }
                )
            }
        }
    }
}
