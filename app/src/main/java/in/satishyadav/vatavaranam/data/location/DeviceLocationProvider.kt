package `in`.satishyadav.vatavaranam.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Safe wrapper around FusedLocationProviderClient + Android Geocoder reverse-lookup.
 * Never crashes or blocks if location permissions are denied or location providers are disabled.
 */
class DeviceLocationProvider(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.isLocationEnabled
            } else {
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
    }

    suspend fun getCurrentLocation(): SavedLocation? {
        if (!hasLocationPermission() || !isLocationEnabled()) return null

        val location = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            runCatching { fetchCurrentOrLastLocation() }.getOrNull()
        } ?: return null

        return reverseGeocodeOrFallback(location.latitude, location.longitude)
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentOrLastLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellationToken = CancellationTokenSource()
            continuation.invokeOnCancellation { cancellationToken.cancel() }

            runCatching {
                fusedClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationToken.token
                ).addOnSuccessListener { current ->
                    if (current != null) {
                        if (continuation.isActive) continuation.resume(current)
                    } else {
                        fetchLastKnownLocation(continuation)
                    }
                }.addOnFailureListener {
                    fetchLastKnownLocation(continuation)
                }
            }.onFailure {
                if (continuation.isActive) continuation.resume(null)
            }
        }

    @SuppressLint("MissingPermission")
    private fun fetchLastKnownLocation(
        continuation: kotlinx.coroutines.CancellableContinuation<Location?>
    ) {
        runCatching {
            fusedClient.lastLocation
                .addOnSuccessListener { last ->
                    if (continuation.isActive) continuation.resume(last)
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(null)
                }
        }.onFailure {
            if (continuation.isActive) continuation.resume(null)
        }
    }

    private suspend fun reverseGeocodeOrFallback(latitude: Double, longitude: Double): SavedLocation {
        val address = withTimeoutOrNull(GEOCODER_TIMEOUT_MS) {
            fetchAddress(latitude, longitude)
        }

        val coordLabel = String.format(Locale.US, "%.2f°, %.2f°", latitude, longitude)
        val placeName = address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: coordLabel

        return SavedLocation(
            name = placeName,
            admin1 = address?.adminArea.orEmpty(),
            country = address?.countryName.orEmpty(),
            countryCode = address?.countryCode.orEmpty(),
            latitude = latitude,
            longitude = longitude,
            isCurrentGps = true,
            sortOrder = 0,
            addedAt = System.currentTimeMillis()
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun fetchAddress(latitude: Double, longitude: Double): Address? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (continuation.isActive) {
                                continuation.resume(addresses.firstOrNull())
                            }
                        }
                    }.onFailure {
                        if (continuation.isActive) continuation.resume(null)
                    }
                }
            } else {
                runCatching {
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }

    companion object {
        private const val LOCATION_TIMEOUT_MS = 8_000L
        private const val GEOCODER_TIMEOUT_MS = 3_000L
    }
}
