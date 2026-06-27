package com.example.utdpmipadang.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.navigation.Routes
import com.example.utdpmipadang.ui.admin.components.AdminHeader
import com.example.utdpmipadang.ui.admin.components.AdminMenuCard
import com.example.utdpmipadang.ui.admin.components.DashboardStatCard
import com.example.utdpmipadang.viewmodel.AdminUserViewModel
import androidx.compose.material.icons.filled.Logout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboard(
    navController: NavController
) {

    val adminUserVM: AdminUserViewModel =
        viewModel()

    LaunchedEffect(Unit) {

        adminUserVM.loadUsers()
    }

    val userList =
        adminUserVM.userList

    val totalPendonor =
        userList.count {
            it.role_id == 4
        }

    val totalPMI =
        userList.count {
            it.role_id == 2
        }

    val totalRS =
        userList.count {
            it.role_id == 3
        }

    val totalAdmin =
        userList.count {
            it.role_id == 1
        }


    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    androidx.compose.ui.Alignment.Top

            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    AdminHeader(

                        title = "Super Admin",

                        subtitle =
                            "Monitoring dan kontrol sistem donor darah"

                    )
                }

                IconButton(

                    onClick = {

                        navController.navigate(Routes.LOGIN) {

                            popUpTo(0) {
                                inclusive = true
                            }
                        }
                    }

                ) {

                    Icon(

                        imageVector = Icons.Default.Logout,

                        contentDescription = "Logout"
                    )
                }
            }
        }
            item {

                Text(

                    text = "Statistik Pengguna",

                    style =
                        MaterialTheme.typography.titleMedium

                )
            }

            item {

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    DashboardStatCard(

                        title = "Pendonor",

                        value =
                            totalPendonor.toString(),

                        color =
                            Color(0xFFD32F2F),

                        modifier =
                            Modifier.weight(1f)

                    )

                    DashboardStatCard(

                        title = "PMI",

                        value =
                            totalPMI.toString(),

                        color =
                            Color(0xFF1976D2),

                        modifier =
                            Modifier.weight(1f)

                    )
                }
            }

            item {

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    DashboardStatCard(

                        title = "Rumah Sakit",

                        value =
                            totalRS.toString(),

                        color =
                            Color(0xFF388E3C),

                        modifier =
                            Modifier.weight(1f)

                    )

                    DashboardStatCard(

                        title = "Admin",

                        value =
                            totalAdmin.toString(),

                        color =
                            Color(0xFFF57C00),

                        modifier =
                            Modifier.weight(1f)

                    )
                }
            }

            item {

                Text(

                    text = "Menu Super Admin",

                    style =
                        MaterialTheme.typography.titleMedium

                )
            }

            item {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    AdminMenuCard(
                        title = "Kelola User",
                        icon = Icons.Default.Person,
                        onClick = {
                            navController.navigate("admin_users")
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AdminMenuCard(
                        title = "Laporan",
                        icon = Icons.Default.Assessment,
                        onClick = {
                            navController.navigate("admin_reports")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
