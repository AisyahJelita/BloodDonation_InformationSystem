package com.example.utdpmipadang.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.utdpmipadang.ui.admin.AdminAddUserScreen
import com.example.utdpmipadang.ui.admin.AdminResetPasswordScreen
import com.example.utdpmipadang.ui.admin.AdminUserScreen

import com.example.utdpmipadang.ui.auth.LoginScreen
import com.example.utdpmipadang.ui.auth.RegisterScreen
import com.example.utdpmipadang.ui.auth.UserRole
import com.example.utdpmipadang.ui.home.HomeScreen

import com.example.utdpmipadang.ui.pendonor.*
import com.example.utdpmipadang.ui.pmi.PMIDashboard
import com.example.utdpmipadang.ui.rumah_sakit.RumahSakitDashboard
import com.example.utdpmipadang.ui.admin.SuperAdminDashboard
import com.example.utdpmipadang.ui.pmi.DonorProcessScreen
import com.example.utdpmipadang.ui.pmi.PMIDashboard
import com.example.utdpmipadang.ui.pmi.PMIHelpScreen
import com.example.utdpmipadang.ui.pmi.PMIHistoryScreen
import com.example.utdpmipadang.ui.pmi.PMINotificationScreen
import com.example.utdpmipadang.ui.pmi.PMIProfileDetailScreen
import com.example.utdpmipadang.ui.pmi.PMIUrgentScreen
import com.example.utdpmipadang.ui.pendonor.PermintaanDarahScreen
import com.example.utdpmipadang.ui.pmi.DistributionScreen
import com.example.utdpmipadang.ui.pmi.EventScreen
import com.example.utdpmipadang.ui.rs.RSDistributionScreen
import com.example.utdpmipadang.ui.rs.RSHelpScreen
import com.example.utdpmipadang.ui.rs.RSHistoryScreen
import com.example.utdpmipadang.ui.rs.RSNotificationScreen
import com.example.utdpmipadang.ui.rs.RSProfileDetailScreen
import com.example.utdpmipadang.ui.rs.RSProfileScreen
import com.example.utdpmipadang.ui.rs.RSRequestScreen
import com.example.utdpmipadang.ui.admin.AdminEditUserScreen
import com.example.utdpmipadang.ui.admin.AdminLogScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {

        // ===== LOGIN =====
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { role ->
                    navController.navigate("${Routes.HOME}/${role.name}") {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // ===== REGISTER =====
        composable(Routes.REGISTER) {
            RegisterScreen(navController)
        }

        // ===== HOME (ROUTER) =====
        composable(
            route = "${Routes.HOME}/{role}",
            arguments = listOf(
                navArgument("role") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val roleName =
                backStackEntry.arguments?.getString("role")
                    ?: UserRole.PENDONOR.name

            val role = try {
                UserRole.valueOf(roleName)
            } catch (e: Exception) {
                UserRole.PENDONOR
            }

            HomeScreen(role, navController)
        }

        // ===== DASHBOARD PER ROLE =====
        composable("pendonorDashboard") {
            PendonorDashboard(navController)
        }

        composable("pmiDashboard") {
            PMIDashboard(navController)
        }

        composable("rsDashboard") {
            RumahSakitDashboard(navController)
        }

        composable("adminDashboard") {
            SuperAdminDashboard(navController)
        }

        // ===== PENDONOR MENU =====
        composable("akun") {
            AkunScreen(navController)
        }

        composable(Routes.PENDONOR_JADWAL) {
            JadwalDonorScreen()
        }

        composable(Routes.PENDONOR_RIWAYAT) {
            RiwayatDonorScreen()
        }

        composable(Routes.PENDONOR_LOKASI) {
            LokasiDonorScreen()
        }

        composable(Routes.PENDONOR_PERMINTAAN) {
            PermintaanDarahScreen()
        }

        composable("profile_detail") {
            ProfileDetailScreen(navController)
        }

        composable("notification") {
            NotificationScreen(navController)
        }

        composable("help") {
            HelpScreen(navController)
        }

        composable("pmi_urgent") {
            PMIUrgentScreen(navController)
        }


        composable("pmi_notification") {
            PMINotificationScreen(navController)
        }

        composable("pmi_help") {
            PMIHelpScreen(navController)
        }

        composable("pmi_profile") {
            PMIProfileDetailScreen(navController)
        }

        composable("pmi_history") {
            PMIHistoryScreen()
        }

        composable("donor_process") {
            DonorProcessScreen()
        }


        composable("pmi_distribution") {
            DistributionScreen()

        }

        composable("event_screen") {
            EventScreen()
        }

        composable("rs_profile") {
            RSProfileScreen()
        }

        composable("rs_profile_detail") {
            RSProfileDetailScreen(navController)
        }

        composable("rs_notification") {
            RSNotificationScreen(navController)
        }

        composable("rs_help") {
            RSHelpScreen(navController)
        }

        composable("rs_request") {
            RSRequestScreen(navController)
        }

        composable("rs_distribution") {
            RSDistributionScreen(
                navController = navController
            )
        }

        composable("rs_history") {
            RSHistoryScreen(
                navController = navController
            )
        }

        composable ("rs_notification") {
            RSNotificationScreen(navController)
        }

        composable("admin_users") {
            AdminUserScreen(navController)
        }

        composable("admin_add_user") {
            AdminAddUserScreen(
                navController
            )
        }

        composable(
            route = "admin_reset_password/{id}"
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            AdminResetPasswordScreen(
                navController = navController,
                userId = id
            )
        }

        composable("admin_edit_user/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
            AdminEditUserScreen(
                navController = navController,
                userId = id
            )
        }

        composable("admin_reports") {
            AdminLogScreen(navController)
        }

    }
}
