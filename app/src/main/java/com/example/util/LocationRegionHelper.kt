package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.CityCoordinate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

object LocationRegionHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    suspend fun detectCurrentRegion(context: Context): Result<CityCoordinate> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("يرجى السماح بإذن الموقع لتحديد منطقتك وحساب الأذان"))
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("خدمة الموقع غير متوفرة في هذا الجهاز"))

        val location = fetchBestLocation(context, locationManager)
            ?: return Result.failure(IllegalStateException("تعذر التقاط الإحداثيات الحالية. تأكد من تفعيل خدمة الموقع (GPS)."))

        val regionName = resolveRegionName(context, location.latitude, location.longitude)
        val tzOffsetHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0

        return Result.success(
            CityCoordinate(
                name = regionName,
                latitude = location.latitude,
                longitude = location.longitude,
                timeZoneOffsetHours = tzOffsetHours,
                isGpsDetected = true
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchBestLocation(
        context: Context,
        locationManager: LocationManager
    ): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }

        // 1. Try fresh current location on enabled providers (preferring network/coarse first for speed)
        for (provider in providers) {
            val fresh = withTimeoutOrNull(5000L) {
                requestSingleLocation(context, locationManager, provider)
            }
            if (fresh != null) return fresh
        }

        // 2. Fall back to most recent lastKnownLocation across all providers
        val allProviders = runCatching { locationManager.getProviders(true) }.getOrDefault(emptyList())
        return allProviders
            .mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        context: Context,
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) {
                    requestViaListener(locationManager, provider, cont)
                }
            }
        } else {
            requestViaListener(locationManager, provider, cont)
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestViaListener(
        locationManager: LocationManager,
        provider: String,
        cont: kotlinx.coroutines.CancellableContinuation<Location?>
    ) {
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                runCatching { locationManager.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {
                runCatching { locationManager.removeUpdates(this) }
                if (cont.isActive) cont.resume(null)
            }
        }
        cont.invokeOnCancellation {
            runCatching { locationManager.removeUpdates(listener) }
        }
        runCatching {
            locationManager.requestLocationUpdates(
                provider,
                0L,
                0f,
                listener,
                Looper.getMainLooper()
            )
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    private suspend fun resolveRegionName(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String = withContext(Dispatchers.IO) {
        val geocoder = Geocoder(context, Locale("ar"))
        val address: Address? = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3500L) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(latitude, longitude, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }
        }.getOrNull()

        val parts = listOfNotNull(
            address?.subLocality?.takeIf { it.isNotBlank() },
            address?.locality?.takeIf { it.isNotBlank() },
            address?.adminArea?.takeIf { it.isNotBlank() }
        ).distinct()

        if (parts.isNotEmpty()) {
            parts.take(2).joinToString(" - ")
        } else {
            String.format(Locale.US, "موقعي (%.2f, %.2f)", latitude, longitude)
        }
    }

    fun openRegionInGoogleMaps(context: Context, city: CityCoordinate) {
        val label = Uri.encode(city.name)
        val geoUri = Uri.parse("geo:${city.latitude},${city.longitude}?q=${city.latitude},${city.longitude}($label)")
        val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val startedMaps = runCatching {
            context.startActivity(mapsIntent)
            true
        }.getOrDefault(false)

        if (!startedMaps) {
            val webUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${city.latitude},${city.longitude}"
            )
            val fallbackIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallbackIntent) }
        }
    }
}
