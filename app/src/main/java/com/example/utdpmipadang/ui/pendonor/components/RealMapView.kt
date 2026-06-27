package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun RealMapView() {

    val padang = LatLng(-0.9471, 100.4172)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(padang, 12f)
    }

    GoogleMap(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        cameraPositionState = cameraPositionState
    ) {

        // 🔴 Marker utama
        Marker(
            state = MarkerState(position = padang),
            title = "PMI Kota Padang"
        )

        // 🔴 Marker tambahan
        Marker(
            state = MarkerState(position = LatLng(-0.9300, 100.3600)),
            title = "RS M. Djamil"
        )
    }
}