package com.example.utdpmipadang.ui.pendonor.components

import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.ui.pendonor.model.DonorLocation
import com.google.android.gms.location.*
import kotlin.math.roundToInt

@SuppressLint("MissingPermission")
@Composable
fun LocationCardWithRealtime(location: DonorLocation) {

    val context = LocalContext.current

    var distanceText by remember { mutableStateOf("-- km") }

    // 🔹 Fused Location Client
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // 🔹 Request update tiap 5 detik
    val locationRequest = remember {
        LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateDistanceMeters(5f)
            .build()
    }

    // 🔹 Callback realtime
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val userLocation = result.lastLocation ?: return

                val resultDistance = FloatArray(1)

                Location.distanceBetween(
                    userLocation.latitude,
                    userLocation.longitude,
                    location.latitude,
                    location.longitude,
                    resultDistance
                )

                val km = (resultDistance[0] / 1000.0 * 100).roundToInt() / 100.0

                distanceText = "$km km"
            }
        }
    }

    // 🔹 Start & stop update (lifecycle safe)
    DisposableEffect(Unit) {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            context.mainLooper
        )

        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    // 🔹 Kirim ke UI
    LocationCard(
        location = location.copy(distance = distanceText)
    )
}