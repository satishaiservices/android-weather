package `in`.satishyadav.vatavaranam.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import `in`.satishyadav.vatavaranam.domain.model.LocationPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class AndroidLocationProvider(private val context: Context) {

    private val fusedClient by lazy {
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

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocationPoint(): LocationPoint? {
        if (!hasLocationPermission()) return null

        val location = fetchCurrentOrLastLocation() ?: return null
        return resolvePlaceName(location.latitude, location.longitude)
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentOrLastLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellationToken = CancellationTokenSource()
            continuation.invokeOnCancellation { cancellationToken.cancel() }

            fusedClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { current ->
                if (current != null) {
                    if (continuation.isActive) continuation.resume(current)
                } else {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last ->
                            if (continuation.isActive) continuation.resume(last)
                        }
                        .addOnFailureListener {
                            if (continuation.isActive) continuation.resume(null)
                        }
                }
            }.addOnFailureListener {
                fusedClient.lastLocation
                    .addOnSuccessListener { last ->
                        if (continuation.isActive) continuation.resume(last)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            }
        }

    @Suppress("DEPRECATION")
    private suspend fun resolvePlaceName(lat: Double, lon: Double): LocationPoint =
        withContext(Dispatchers.IO) {
            val address = runCatching {
                if (Geocoder.isPresent()) {
                    Geocoder(context, Locale.getDefault())
                        .getFromLocation(lat, lon, 1)
                        ?.firstOrNull()
                } else {
                    null
                }
            }.getOrNull()

            LocationPoint(
                latitude = lat,
                longitude = lon,
                displayName = address?.locality
                    ?: address?.subAdminArea
                    ?: address?.adminArea
                    ?: "Current Location",
                region = address?.adminArea.orEmpty(),
                country = address?.countryName.orEmpty()
            )
        }
}
