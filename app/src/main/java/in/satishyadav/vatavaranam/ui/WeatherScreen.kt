package `in`.satishyadav.vatavaranam.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.satishyadav.vatavaranam.ui.components.AboutDialog
import `in`.satishyadav.vatavaranam.ui.components.AirQualityCard
import `in`.satishyadav.vatavaranam.ui.components.AtmosphericMetricsGrid
import `in`.satishyadav.vatavaranam.ui.components.CitySearchBottomSheet
import `in`.satishyadav.vatavaranam.ui.components.DailyForecastCard
import `in`.satishyadav.vatavaranam.ui.components.HeroWeatherCard
import `in`.satishyadav.vatavaranam.ui.components.HourlyForecastStrip
import `in`.satishyadav.vatavaranam.ui.components.OfflineStaleBanner
import `in`.satishyadav.vatavaranam.ui.components.UnitSettingsDialog
import `in`.satishyadav.vatavaranam.ui.theme.LocalVatavaranamTheme
import `in`.satishyadav.vatavaranam.ui.theme.ThemeFamily
import `in`.satishyadav.vatavaranam.ui.theme.ThemeMode
import `in`.satishyadav.vatavaranam.ui.theme.ThemePickerDialog
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    scheduledIsNight: Boolean,
    onSelectThemeFamily: (ThemeFamily) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMeta = LocalVatavaranamTheme.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showCitySearchSheet by remember { mutableStateOf(false) }
    var showUnitSettings by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.useCurrentGpsLocation()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val pageCount = uiState.savedLocations.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = uiState.activePageIndex.coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )

    LaunchedEffect(uiState.activePageIndex, uiState.savedLocations.size) {
        val target = uiState.activePageIndex.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                viewModel.onPageSelected(settled)
            }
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
                    val activeLoc = uiState.activeLocation
                    Column(
                        modifier = Modifier.clickable { showCitySearchSheet = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activeLoc?.name ?: "Vātāvaraṇam",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeLoc?.isCurrentGps == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = "Live GPS location",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "GPS",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.savedLocations.size > 1) {
                            Spacer(modifier = Modifier.height(4.dp))
                            CityPagerDots(
                                totalCount = uiState.savedLocations.size,
                                activeIndex = uiState.activePageIndex,
                                onSelectPage = { index ->
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                            )
                        } else {
                            Text(
                                text = activeLoc?.subtitle?.ifBlank { themeMeta.palette.paletteName }
                                    ?: themeMeta.palette.paletteName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showCitySearchSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search city"
                        )
                    }
                    IconButton(onClick = { showUnitSettings = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Unit settings"
                        )
                    }
                    IconButton(
                        onClick = {
                            val nextMode = if (themeMeta.isNight) ThemeMode.DAY else ThemeMode.NIGHT
                            onSelectThemeMode(nextMode)
                        }
                    ) {
                        Icon(
                            imageVector = if (themeMeta.isNight) {
                                Icons.Rounded.LightMode
                            } else {
                                Icons.Rounded.DarkMode
                            },
                            contentDescription = "Toggle Day or Night mode"
                        )
                    }
                    IconButton(onClick = { showThemePicker = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Theme palette"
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
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refreshActiveLocation(userInitiated = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.savedLocations.isEmpty() && uiState.isInitialLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val location = uiState.savedLocations.getOrNull(pageIndex)
                    val report = location?.let { uiState.reportsByLocationKey[it.locationKey] }

                    if (report == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isInitialLoading || uiState.isRefreshing) {
                                CircularProgressIndicator()
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text(
                                        text = "No cached weather for ${location?.name ?: "this location"}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Button(onClick = { viewModel.refreshActiveLocation(userInitiated = true) }) {
                                        Text("Fetch Live Weather")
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
                            if (uiState.isOfflineOrStale && pageIndex == uiState.activePageIndex) {
                                item {
                                    OfflineStaleBanner(
                                        updatedAtEpochMillis = report.updatedAtEpochMillis,
                                        onRetry = { viewModel.refreshActiveLocation(userInitiated = true) }
                                    )
                                }
                            }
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
                                DailyForecastCard(
                                    daily = report.daily,
                                    unitPreferences = uiState.unitPreferences
                                )
                            }
                            item {
                                AirQualityCard(airQuality = report.airQuality)
                            }
                            item {
                                AtmosphericMetricsGrid(
                                    report = report,
                                    unitPreferences = uiState.unitPreferences
                                )
                            }
                            item { Spacer(modifier = Modifier.height(20.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showCitySearchSheet) {
        CitySearchBottomSheet(
            searchQuery = uiState.searchQuery,
            searchResults = uiState.searchResults,
            savedLocations = uiState.savedLocations,
            activeLocationId = uiState.activeLocation?.id,
            isSearching = uiState.isSearching,
            onQueryChange = viewModel::onSearchQueryChanged,
            onClearSearch = viewModel::clearSearch,
            onUseCurrentGps = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onSelectSearchResult = viewModel::addAndSelectCity,
            onSelectSavedLocation = viewModel::selectSavedLocation,
            onPinLocation = viewModel::pinLocation,
            onUnpinLocation = viewModel::unpinLocation,
            onDeleteSavedLocation = viewModel::deleteSavedLocation,
            onDismiss = { showCitySearchSheet = false }
        )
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

@Composable
private fun CityPagerDots(
    totalCount: Int,
    activeIndex: Int,
    onSelectPage: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalCount) { index ->
            val isActive = index == activeIndex
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (isActive) 18.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        }
                    )
                    .clickable { onSelectPage(index) }
            )
        }
    }
}
