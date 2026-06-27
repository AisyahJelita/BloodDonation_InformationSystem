package com.example.utdpmipadang.ui.pendonor

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.components.LocationCardWithRealtime
import com.example.utdpmipadang.ui.pendonor.model.DonorLocation
import com.google.accompanist.permissions.*
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*

@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("MissingPermission")
@Composable
fun LokasiDonorScreen() {

    val context = LocalContext.current
    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    var searchQuery by remember { mutableStateOf("") }

    // 🔥 DATA RS LOKAL (BISA KAMU TAMBAH SENDIRI)
    val locations = remember {
        listOf(
            DonorLocation("PMI Kota Padang","Jl. Sudirman No.12",-0.947083,100.417182),
            DonorLocation("RSUP M. Djamil","Jl. Diponegoro",-0.949003,100.360102),
            DonorLocation("RSUD Rasidin","Jl. Prof Hamka",-0.934567,100.387890),
            DonorLocation("RS Siloam Padang","Jl. Khatib Sulaiman",-0.914321,100.360000),
            DonorLocation("RS Hermina Padang","Jl. By Pass",-0.920000,100.370000),
            DonorLocation("RS Tentara Padang","Jl. Dr Wahidin",-0.950000,100.365000)
        )
    }

    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var nearestLocation by remember { mutableStateOf<DonorLocation?>(null) }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // 🔍 SEARCH FILTER LOKAL
    val filteredLocations = locations.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    // PERMISSION
    if (!permissionState.status.isGranted) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Akses lokasi diperlukan")
            Button(onClick = { permissionState.launchPermissionRequest() }) {
                Text("Izinkan Lokasi")
            }
        }
        return
    }

    // 📍 REALTIME LOCATION
    DisposableEffect(Unit) {

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 3000
        ).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return

                val user = LatLng(loc.latitude, loc.longitude)
                userLatLng = user

                var minDistance = Float.MAX_VALUE
                var nearest: DonorLocation? = null

                locations.forEach { place ->
                    val res = FloatArray(1)
                    Location.distanceBetween(
                        user.latitude, user.longitude,
                        place.latitude, place.longitude,
                        res
                    )
                    if (res[0] < minDistance) {
                        minDistance = res[0]
                        nearest = place
                    }
                }

                nearestLocation = nearest
            }
        }

        fusedLocationClient.requestLocationUpdates(
            request,
            callback,
            context.mainLooper
        )

        onDispose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }

    val cameraPositionState = rememberCameraPositionState()

    // AUTO ZOOM
    LaunchedEffect(nearestLocation) {
        nearestLocation?.let {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(it.latitude, it.longitude),
                    14f
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFC62828), Color(0xFFE53935))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Lokasi Terdekat",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    nearestLocation?.name ?: "Mencari...",
                    color = Color.White
                )
            }
        }

        // 🔍 SEARCH BAR
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari rumah sakit...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        // 📋 LIST HASIL SEARCH
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight(0.3f)
                .padding(horizontal = 16.dp)
        ) {
            items(filteredLocations) {
                LocationCardWithRealtime(it)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // 🗺️ MAP
        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = true),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = true,
                zoomControlsEnabled = true
            )
        ) {

            // USER
            userLatLng?.let {
                Marker(
                    state = MarkerState(it),
                    title = "Lokasi Anda"
                )
            }

            // MARKER RS (HASIL FILTER)
            filteredLocations.forEach { loc ->
                Marker(
                    state = MarkerState(LatLng(loc.latitude, loc.longitude)),
                    title = loc.name,
                    icon = if (loc == nearestLocation)
                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    else null
                )
            }

            // POLYLINE
            if (userLatLng != null && nearestLocation != null) {
                Polyline(
                    points = listOf(
                        userLatLng!!,
                        LatLng(nearestLocation!!.latitude, nearestLocation!!.longitude)
                    ),
                    width = 6f,
                    color = Color.Red
                )
            }
        }
    }
}