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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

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

    suspend fun captureRawCoordinates(context: Context): Result<Pair<Double, Double>> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("يرجى السماح بإذن الموقع لالتقاط إحداثيات الفندق أو المبنى بدقة"))
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("خدمة الموقع غير متوفرة في هذا الجهاز"))

        val location = fetchBestLocation(context, locationManager)
            ?: return Result.failure(IllegalStateException("تعذر التقاط الموقع الآن. تأكد من تفعيل GPS ثم حاول مرة أخرى."))

        return Result.success(location.latitude to location.longitude)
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
        val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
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

    fun calculateDistanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return earthRadiusMeters * c
    }

    fun formatDistanceArabic(meters: Double): String {
        val safe = meters.coerceAtLeast(0.0)
        return if (safe < 1000.0) {
            "${safe.roundToInt()} متر"
        } else {
            val km = safe / 1000.0
            String.format(Locale.US, "%.2f كم", km)
        }
    }

    fun calculateBearingDegrees(
        fromLat: Double,
        fromLon: Double,
        toLat: Double,
        toLon: Double
    ): Double {
        val lat1 = Math.toRadians(fromLat)
        val lat2 = Math.toRadians(toLat)
        val dLon = Math.toRadians(toLon - fromLon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun arabicCompassDirection(degrees: Double): String {
        val norm = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            norm < 22.5 || norm >= 337.5 -> "شمال"
            norm < 67.5 -> "شمال شرق"
            norm < 112.5 -> "شرق"
            norm < 157.5 -> "جنوب شرق"
            norm < 202.5 -> "جنوب"
            norm < 247.5 -> "جنوب غرب"
            norm < 292.5 -> "غرب"
            else -> "شمال غرب"
        }
    }

    fun openWalkingDirectionsInGoogleMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String
    ) {
        val navUri = Uri.parse("google.navigation:q=$latitude,$longitude&mode=w")
        val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedNav = runCatching {
            context.startActivity(navIntent)
            true
        }.getOrDefault(false)

        if (!openedNav) {
            val encodedLabel = Uri.encode(label)
            val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
            val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val openedGeo = runCatching {
                context.startActivity(geoIntent)
                true
            }.getOrDefault(false)

            if (!openedGeo) {
                val webUri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude&travelmode=walking"
                )
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, webUri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                }
            }
        }
    }
}

