package com.example.taskappsfornexus.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val locationName: String
)

@Singleton
class LocationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }
    
    private val geocoder: Geocoder by lazy {
        Geocoder(context, Locale.getDefault())
    }
    
    suspend fun getCurrentLocation(): Location? = suspendCancellableCoroutine { continuation ->
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        
        val cancellationTokenSource = CancellationTokenSource()
        
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            continuation.resume(location)
        }.addOnFailureListener {
            continuation.resume(null)
        }
        
        continuation.invokeOnCancellation {
            cancellationTokenSource.cancel()
        }
    }
    
    suspend fun getCurrentLocationWithName(): LocationInfo? = suspendCancellableCoroutine { continuation ->
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        
        val cancellationTokenSource = CancellationTokenSource()
        
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                val locationName = getLocationName(location.latitude, location.longitude)
                val locationInfo = LocationInfo(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = locationName
                )
                continuation.resume(locationInfo)
            } else {
                continuation.resume(null)
            }
        }.addOnFailureListener {
            continuation.resume(null)
        }
        
        continuation.invokeOnCancellation {
            cancellationTokenSource.cancel()
        }
    }
    
    private fun getLocationName(latitude: Double, longitude: Double): String {
        return try {
            val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                buildString {
                    address.featureName?.let { append(it).append(", ") }
                    address.thoroughfare?.let { append(it).append(", ") }
                    address.locality?.let { append(it).append(", ") }
                    address.adminArea?.let { append(it).append(", ") }
                    address.countryName?.let { append(it) }
                }.removeSuffix(", ").ifEmpty { 
                    "Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}" 
                }
            } else {
                "Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}"
            }
        } catch (e: Exception) {
            "Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}"
        }
    }
    
    /**
     * Public method to get location name from coordinates
     * Can be called from any component that needs to display location names
     */
    suspend fun getLocationNameFromCoordinates(latitude: Double, longitude: Double): String = 
        suspendCancellableCoroutine { continuation ->
            try {
                val locationName = getLocationName(latitude, longitude)
                continuation.resume(locationName)
            } catch (e: Exception) {
                continuation.resume("Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}")
            }
        }
}