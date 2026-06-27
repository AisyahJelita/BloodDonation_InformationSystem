package com.example.utdpmipadang.ui.home

import android.util.Log
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.utdpmipadang.ui.auth.UserRole

@Composable
fun HomeScreen(
    role: UserRole,
    navController: NavController
) {

    Log.d("HOME_DEBUG", "Masuk HomeScreen dengan role: $role")

    // 🔥 ROUTING BERDASARKAN ROLE
    LaunchedEffect(role) {

        when (role) {

            UserRole.PENDONOR -> {
                Log.d("HOME_DEBUG", "Navigate → PendonorDashboard")
                navController.navigate("pendonorDashboard") {
                    popUpTo("home") { inclusive = true }
                }
            }

            UserRole.PMI -> {
                Log.d("HOME_DEBUG", "Navigate → PMIDashboard")
                navController.navigate("pmiDashboard") {
                    popUpTo("home") { inclusive = true }
                }
            }

            UserRole.RUMAH_SAKIT -> {
                Log.d("HOME_DEBUG", "Navigate → RSDashboard")
                navController.navigate("rsDashboard") {
                    popUpTo("home") { inclusive = true }
                }
            }

            UserRole.SUPER_ADMIN -> {
                Log.d("HOME_DEBUG", "Navigate → AdminDashboard")
                navController.navigate("adminDashboard") {
                    popUpTo("home") { inclusive = true }
                }
            }
        }
    }
}