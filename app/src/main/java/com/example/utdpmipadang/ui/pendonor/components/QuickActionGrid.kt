package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.utdpmipadang.navigation.Routes

@Composable
fun QuickActionGrid(navController: NavController) {

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            MenuItemCard(
                title = "Jadwal",
                subtitle = "Cek jadwal donor",
                icon = Icons.Default.DateRange,
                onClick = {
                    navController.navigate(Routes.PENDONOR_JADWAL)
                },
                modifier = Modifier.weight(1f)
            )

            MenuItemCard(
                title = "Riwayat",
                subtitle = "Riwayat donor kamu",
                icon = Icons.Default.History,
                onClick = {
                    navController.navigate(Routes.PENDONOR_RIWAYAT)
                },
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            MenuItemCard(
                title = "Lokasi",
                subtitle = "Cari PMI terdekat",
                icon = Icons.Default.Place,
                onClick = {
                    navController.navigate(Routes.PENDONOR_LOKASI)
                },
                modifier = Modifier.weight(1f)
            )

            MenuItemCard(
                title = "Permintaan",
                subtitle = "Butuh donor cepat",
                icon = Icons.Default.Favorite,
                onClick = {
                    navController.navigate(Routes.PENDONOR_PERMINTAAN)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}