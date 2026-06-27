package com.example.utdpmipadang.ui.pendonor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.data.remote.UrgentRequest
import com.example.utdpmipadang.ui.pendonor.components.BloodRequestCard
import com.example.utdpmipadang.ui.pendonor.components.UrgentRequestCard
import com.example.utdpmipadang.ui.pendonor.components.UrgentSliderItem
import com.example.utdpmipadang.ui.pendonor.model.BloodRequest
import com.example.utdpmipadang.utils.NotificationHelper
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.utils.convertDateToMillis
import com.example.utdpmipadang.viewmodel.DashboardViewModel
import com.example.utdpmipadang.viewmodel.DonorParticipantViewModel
import com.example.utdpmipadang.viewmodel.PmiRequestViewModel

@Composable
fun PermintaanDarahScreen() {

    val context = LocalContext.current
    val session = SessionManager(context)

    val userCode = session.getUserCode() ?: ""
    val userName = session.getUserName() ?: ""

    val requestViewModel: PmiRequestViewModel = viewModel()
    val participantViewModel: DonorParticipantViewModel = viewModel()

    val urgentList = requestViewModel.urgentList

    val dashboardViewModel: DashboardViewModel = viewModel()

    val lastDonorMillis =
        convertDateToMillis(
            dashboardViewModel.dashboardData?.profile?.lastDonorDate
        )

    val now = System.currentTimeMillis()

    val daysPassed =
        ((now - lastDonorMillis) / (1000 * 60 * 60 * 24)).toInt()

    val canDonate =
        lastDonorMillis == 0L || daysPassed >= 60

    val remainingDays =
        if (lastDonorMillis == 0L) {
            0
        } else {
            (60 - daysPassed).coerceAtLeast(0)
        }

    // =========================
    // 🔥 LOAD DATA
    // =========================
    LaunchedEffect(Unit) {

        dashboardViewModel.loadDashboard(userCode)

        requestViewModel.loadUrgent("approved")

        participantViewModel.checkPendingDonor(userCode)

        kotlinx.coroutines.delay(1000)

        requestViewModel.urgentList.forEach {

            participantViewModel.loadParticipants(it.id)
        }

        if (urgentList.isNotEmpty()) {
            NotificationHelper.showNotification(context)
        }
    }

    // =========================
    // 🔥 MAP API → UI
    // =========================
    val requests: List<BloodRequest> =
        urgentList.map { item: UrgentRequest ->

            BloodRequest(
                id = item.id,
                patient_name = item.patient_name,
                bloodtype = item.blood_type,
                location = item.location,
                amount = item.amount ?: 0,
                status = "URGENT",
                contact = item.contact ?: "-",
                message = item.message ?: "-",
                created_at = item.created_at
            )
        }

    // =========================
    // 🔥 SLIDER DATA
    // =========================
    val sliderItems =
        urgentList.map {

            UrgentSliderItem(
                requestId = it.id,
                bloodType = it.blood_type,
                location = it.location
            )
        }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // =========================
        // 🔴 HEADER
        // =========================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFC62828),
                            Color(0xFFE53935)
                        )
                    )
                )
                .padding(20.dp)
        ) {

            Column {

                Text(
                    text = "Permintaan Darah",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Bantu sesama, setetes darahmu sangat berarti ❤️",
                    color = Color.White
                )
            }
        }

        // =========================

        // =========================
        // 📋 LIST REQUEST
        // =========================
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {

            if (requests.isEmpty()) {

                item {

                    Text(
                        text = "Tidak ada permintaan darah saat ini",
                        color = Color.Gray
                    )
                }

            } else {

                items(requests) { item ->

                    BloodRequestCard(
                        request = item,
                        userCode = userCode,
                        userName = userName,
                        userBloodType = dashboardViewModel.userBloodType,
                        participantViewModel = participantViewModel,

                        canDonate = canDonate,

                        remainingDays = remainingDays
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}