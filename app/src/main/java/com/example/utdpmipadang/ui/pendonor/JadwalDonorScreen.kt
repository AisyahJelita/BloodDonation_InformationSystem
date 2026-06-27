package com.example.utdpmipadang.ui.pendonor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.data.remote.Event
import com.example.utdpmipadang.ui.pendonor.components.ScheduleCard
import com.example.utdpmipadang.ui.pendonor.model.DonorSchedule
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.utils.convertDateToMillis
import com.example.utdpmipadang.viewmodel.DashboardViewModel
import com.example.utdpmipadang.viewmodel.DonorParticipantViewModel

@Composable
fun JadwalDonorScreen() {

    val context = LocalContext.current

    val session = SessionManager(context)

    val userCode =
        session.getUserCode() ?: ""

    val dashboardViewModel: DashboardViewModel = viewModel()

    val participantViewModel: DonorParticipantViewModel = viewModel()

    val dashboardData = dashboardViewModel.dashboardData

    val profile = dashboardData?.profile

    val events = dashboardData?.events

    val lastDonorMillis =
        convertDateToMillis(profile?.lastDonorDate)

    val now = System.currentTimeMillis()

    val daysPassed =
        ((now - lastDonorMillis) / (1000 * 60 * 60 * 24)).toInt()

    val canDonateRoutine =
        lastDonorMillis == 0L || daysPassed >= 60

    val remainingDays =

        if (lastDonorMillis == 0L) {

            0

        } else {

            (60 - daysPassed).coerceAtLeast(0)
        }
    LaunchedEffect(Unit) {

        session.getUserCode()?.let { userCode ->

            dashboardViewModel.loadDashboard(
                userCode
            )
        }
        participantViewModel.loadRegisteredEvents(
            session.getUserCode() ?: ""
        )

        participantViewModel.checkPendingDonor(userCode)
    }
    val scheduleList = remember {
        mutableStateListOf<DonorSchedule>()
    }


    LaunchedEffect(

        events,

        participantViewModel.registeredEventIds

    ) {

        scheduleList.clear()

        events?.forEach { event ->

            scheduleList.add(

                DonorSchedule(

                    id = event.id,

                    title = event.title ?: "-",

                    location = event.location ?: "-",

                    startDate = event.start_datetime ?: "-",

                    endDate = event.end_datetime ?: "-",

                    description = event.description ?: "-",

                    type = "EVENT",

                    isRegistered =
                        event.id in participantViewModel.registeredEventIds

                )
            )
        }
    }


    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .padding(16.dp)

    ) {

        Text(

            text = "Jadwal Donor",

            style =
                MaterialTheme.typography
                    .headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Donor Rutin PMI",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Donor darah reguler di PMI Kota Padang"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(

                            onClick = {

                                session.getUserCode()?.let {

                                    participantViewModel.registerRoutineDonor(
                                        userCode = it,
                                        name = profile?.name ?: "",
                                        bloodType = profile?.bloodType ?: ""
                                    ) { success, message ->

                                        Toast.makeText(
                                            context,
                                            message,
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        if (success) {

                                            participantViewModel.checkPendingDonor(it)
                                        }
                                    }
                                }
                            },

                            enabled =
                                canDonateRoutine &&
                                        !participantViewModel.hasPendingDonor,

                            modifier = Modifier.fillMaxWidth(),

                            colors = ButtonDefaults.buttonColors(

                                containerColor =
                                    if (
                                        participantViewModel.hasPendingDonor ||
                                        !canDonateRoutine
                                    )
                                        Color.LightGray
                                    else
                                        Color(0xFFC62828),

                                contentColor = Color.White,

                                disabledContainerColor = Color.LightGray,

                                disabledContentColor = Color.White
                            )

                        ) {

                            Text(

                                text = when {

                                    participantViewModel.hasPendingDonor ->

                                        "Donor Lain Sedang Diproses"

                                    !canDonateRoutine ->

                                        "Tunggu $remainingDays Hari Lagi"

                                    else ->

                                        "Donor Sekarang"
                                }
                            )
                        }
                    }
                }
            }

            itemsIndexed(scheduleList) { index, schedule ->

                ScheduleCard(

                    schedule = schedule,

                    hasPendingDonor =
                        participantViewModel.hasPendingDonor,

                    canDonateRoutine =
                        canDonateRoutine,

                    remainingDays =
                        remainingDays,

                    onDonateNow = {

                        session.getUserCode()?.let {

                            participantViewModel
                                .registerEventDonor(

                                    userCode = it,

                                    eventId = schedule.id,

                                    donorType = "EVENT",

                                    onResult = { success, message ->

                                        if (success) {

                                            scheduleList[index] =
                                                schedule.copy(
                                                    isRegistered = true
                                                )

                                            participantViewModel.checkPendingDonor(it)
                                            participantViewModel.loadRegisteredEvents(it)

                                            Toast.makeText(
                                                context,
                                                "Berhasil daftar donor",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {

                                            if (message.contains("Sudah terdaftar")) {

                                                scheduleList[index] =
                                                    schedule.copy(
                                                        isRegistered = true
                                                    )
                                            }

                                            Toast.makeText(

                                                context,

                                                message,

                                                Toast.LENGTH_SHORT

                                            ).show()
                                        }
                                    }
                                )
                        }

                    }
                )
            }
        }
    }
}