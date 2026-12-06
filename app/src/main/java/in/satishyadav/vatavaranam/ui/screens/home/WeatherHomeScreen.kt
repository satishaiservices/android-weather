package `in`.satishyadav.vatavaranam.ui.screens.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.satishyadav.vatavaranam.ui.components.AboutDialog
import `in`.satishyadav.vatavaranam.ui.components.AirQualityCard
import `in`.satishyadav.vatavaranam.ui.components.AtmosphericMetricsGrid
import `in`.satishyadav.vatavaranam.ui.components.DailyForecastCard
import `in`.satishyadav.vatavaranam.ui.components.HeroWeatherCard
import `in`.satishyadav.vatavaranam.ui.components.HourlyForecastStrip
import `in`.satishyadav.vatavaranam.ui.components.UnitSettingsDialog
import `in`.satishyadav.vatavaranam.ui.theme.LocalVatavaranamTheme
import `in`.satishyadav.vatavaranam.ui.theme.ThemeFamily
import `in`.satishyadav.vatavaranam.ui.theme.ThemeMode
import `in`.satishyadav.vatavaranam.ui.theme.ThemePickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherHomeScreen(
    viewModel: WeatherHomeViewModel,
    scheduledIsNight: Boolean,
    onSelectThemeFamily: (ThemeFamily) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onOpenSearch: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMeta = LocalVatavaranamTheme.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showThemePicker by remember { mutableStateOf(false) }
    var showUnitSettings by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.useCurrentDeviceLocation()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.dismissError()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = "Vātāvaraṇam",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${themeMeta.family.displayName} • ${themeMeta.palette.paletteName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search locations"
                        )
                    }
                    IconButton(
                        onClick = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Use device location"
                        )
                    }
                    IconButton(onClick = { viewModel.refreshActiveLocation() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh weather"
                        )
                    }
                    IconButton(onClick = { showUnitSettings = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Measurement units"
                        )
                    }
                    IconButton(onClick = { showThemePicker = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Select theme"
                        )
                    }
                    IconButton(onClick = { showAboutDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "About Vātāvaraṇam"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.report != null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            val report = uiState.report
            if (report == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = "Ready to fetch live Open-Meteo weather",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = { viewModel.refreshActiveLocation() }) {
                                Text("Load Weather")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        HeroWeatherCard(
                            report = report,
                            unitPreferences = uiState.unitPreferences
                        )
                    }
                    item {
                        HourlyForecastStrip(
                            hourly = report.hourly,
                            unitPreferences = uiState.unitPreferences
                        )
                    }
                    item {
                        AtmosphericMetricsGrid(
                            report = report,
                            unitPreferences = uiState.unitPreferences
                        )
                    }
                    item {
                        AirQualityCard(airQuality = report.airQuality)
                    }
                    item {
                        DailyForecastCard(
                            daily = report.daily,
                            unitPreferences = uiState.unitPreferences
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showUnitSettings) {
        UnitSettingsDialog(
            unitPreferences = uiState.unitPreferences,
            onSelectTemperatureUnit = viewModel::setTemperatureUnit,
            onSelectWindSpeedUnit = viewModel::setWindSpeedUnit,
            onSelectPressureUnit = viewModel::setPressureUnit,
            onDismiss = { showUnitSettings = false }
        )
    }

    if (showThemePicker) {
        ThemePickerDialog(
            selectedFamily = themeMeta.family,
            selectedMode = themeMeta.mode,
            scheduledIsNight = scheduledIsNight,
            onSelectFamily = onSelectThemeFamily,
            onSelectMode = onSelectThemeMode,
            onDismiss = { showThemePicker = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }
}
