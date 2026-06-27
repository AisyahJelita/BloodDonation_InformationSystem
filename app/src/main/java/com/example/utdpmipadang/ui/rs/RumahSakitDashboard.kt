package com.example.utdpmipadang.ui.rumah_sakit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.ui.pmi.components.ProfileBottomSheet
import com.example.utdpmipadang.ui.rumah_sakit.components.DashboardStatCard
import com.example.utdpmipadang.ui.rumah_sakit.components.LastRequestCard
import com.example.utdpmipadang.ui.rumah_sakit.components.RSHeader
import com.example.utdpmipadang.ui.rumah_sakit.components.RSMenuCard
import com.example.utdpmipadang.viewmodel.RSProfileViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.RSDashboardViewModel


@Composable
fun RumahSakitDashboard(
    navController: NavController
) {

    val profileVM: RSProfileViewModel =
        viewModel()

    val dashboardVM: RSDashboardViewModel =
        viewModel()

    val context = LocalContext.current

    val session = remember {
        SessionManager(context)
    }
    var showProfileSheet by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        session.getUserCode()?.let { userCode ->

            profileVM.loadProfile(
                userCode
            )

            dashboardVM.loadDashboard(
                userCode
            )
        }
    }

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        // HEADER
        item {

            RSHeader(

                hospitalName =
                    profileVM.profile?.name
                        ?: "Rumah Sakit",

                onProfileClick = {

                    showProfileSheet = true
                }
            )
        }

        // STATISTIK
        item {

            Row(

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                DashboardStatCard(

                    title = "Request Aktif",

                    value =
                        dashboardVM
                            .requestAktif
                            .toString(),

                    color = Color(0xFFD32F2F),

                    modifier = Modifier.weight(1f)
                )

                DashboardStatCard(

                    title = "Menunggu",

                    value =
                        dashboardVM
                            .menunggu
                            .toString(),

                    color = Color(0xFFFF9800),

                    modifier = Modifier.weight(1f)
                )
            }
        }

        // REQUEST TERAKHIR
        item {

            LastRequestCard(

                patientName =
                    dashboardVM
                        .lastRequest
                        ?.patient_name
                        ?: "-",

                bloodType =
                    dashboardVM
                        .lastRequest
                        ?.blood_type
                        ?: "-",

                amount =
                    dashboardVM
                        .lastRequest
                        ?.amount
                        ?.toString()
                        ?: "-",

                status =
                    dashboardVM
                        .lastRequest
                        ?.status
                        ?: "-"
            )
        }

        // MENU BARIS PERTAMA
        item {

            Row(

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                RSMenuCard(

                    title = "Permintaan Darah",

                    icon = Icons.Default.Favorite,

                    onClick = {

                        navController.navigate(
                            "rs_request"
                        )
                    },

                    modifier = Modifier.weight(1f)
                )

                RSMenuCard(

                    title = "Distribusi Darah",

                    icon = Icons.Default.LocalShipping,

                    onClick = {

                        navController.navigate(
                            "rs_distribution"
                        )
                    },

                    modifier = Modifier.weight(1f)
                )
            }
        }

        // MENU BARIS KEDUA
        item {

            Row(

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                RSMenuCard(

                    title = "Riwayat",

                    icon = Icons.Default.History,

                    onClick = {

                        navController.navigate(
                            "rs_history"
                        )
                    },

                    modifier = Modifier.weight(1f)
                )



            }
        }
    }

    // PROFILE BOTTOM SHEET

    if (showProfileSheet) {

        ProfileBottomSheet(

            name =
                profileVM.profile?.name
                    ?: "-",

            email =
                profileVM.profile?.email
                    ?: "-",

            photoUrl =
                profileVM.profile?.photo_url,

            onDismiss = {

                showProfileSheet = false
            },

            onProfileClick = {

                showProfileSheet = false

                navController.navigate(
                    "rs_profile_detail"
                )
            },

            onNotificationClick = {
                showProfileSheet = false
                navController.navigate(
                    "rs_notification"
                )

            },

            onHelpClick = {

                showProfileSheet = false

                navController.navigate(
                    "rs_help"
                )
            },

            onLogout = {

                navController.navigate(
                    "login"
                ) {

                    popUpTo(0)
                }
            },

            onChangePhotoClick = {

                navController.navigate(
                    "rs_profile"
                )
            }
        )
    }
}