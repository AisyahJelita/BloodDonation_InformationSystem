package com.example.utdpmipadang.ui.pendonor.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.model.BloodRequest
import com.example.utdpmipadang.viewmodel.DonorParticipantViewModel

@Composable
fun BloodRequestCard(

    request: BloodRequest,

    userCode: String,

    userName: String,

    userBloodType: String,

    participantViewModel: DonorParticipantViewModel,

    canDonate: Boolean,

    remainingDays: Int
){

    val context = LocalContext.current

    var isLoading by remember {
        mutableStateOf(false)
    }

    // 🔥 LOAD PARTICIPANT SETIAP CARD
    LaunchedEffect(request.id) {

        participantViewModel.loadParticipants(
            request.id
        )
    }

    val participants =
        participantViewModel.participantMap[request.id]
            ?: emptyList()

    val myParticipant =
        participants.find {
            it.user_code == userCode
        }


    val alreadyJoined =
        myParticipant != null

    val isCompleted =
        myParticipant?.status == "completed"

    val isRejected =
        myParticipant?.status == "rejected"

    val bgColor =
        if (request.status == "URGENT") {
            Color(0xFFFFEBEE)
        } else {
            Color(0xFFF5F5F5)
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {

        Column(
            modifier = Modifier
                .background(bgColor)
                .padding(18.dp)
        ) {

            // =========================
            // 🔴 HEADER
            // =========================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = request.patient_name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = request.created_at ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD32F2F)
                ) {

                    Text(
                        text = request.status,
                        color = Color.White,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // =========================
            // 🩸 INFO
            // =========================
            RequestInfoRow(
                icon = {
                    Icon(
                        Icons.Default.Bloodtype,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                },
                title = "Golongan Darah",
                value = request.bloodtype
            )

            Spacer(modifier = Modifier.height(10.dp))

            RequestInfoRow(
                icon = {
                    Icon(
                        Icons.Default.LocalHospital,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                },
                title = "Jumlah Dibutuhkan",
                value = "${request.amount} Kantong"
            )

            Spacer(modifier = Modifier.height(10.dp))

            RequestInfoRow(
                icon = {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                },
                title = "Lokasi",
                value = request.location
            )

            if (request.message.isNotEmpty()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = request.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =========================
            // 🔥 BUTTON DONOR
            // =========================
            Button(

                onClick = {

                    if (
                        !alreadyJoined &&
                        !isCompleted &&
                        !isRejected
                    ) {

                        isLoading = true

                        android.util.Log.d(
                            "JOIN_DEBUG",
                            "requestId=${request.id}, userCode=$userCode, userName=$userName"
                        )

                        participantViewModel.joinDonorRequest(
                            requestId = request.id,
                            userCode = userCode,
                            name = userName,
                            bloodType = userBloodType
                        ) { success, message ->

                            isLoading = false

                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()

                            if (success) {

                                // Reload peserta request ini
                                participantViewModel.loadParticipants(
                                    request.id
                                )

                                // 🔥 Refresh status pending donor
                                participantViewModel.checkPendingDonor(
                                    userCode
                                )
                            }
                        }
                    }
                },

                modifier = Modifier.fillMaxWidth(),
                enabled =

                    !participantViewModel.hasPendingDonor &&

                            canDonate &&

                            !alreadyJoined &&

                            !isCompleted &&

                            !isRejected &&

                            !isLoading,

                shape = RoundedCornerShape(14.dp),

                colors = ButtonDefaults.buttonColors(

                    containerColor = when {

                        isCompleted ->
                            Color(0xFF2E7D32)

                        isRejected ->
                            Color(0xFFD32F2F)

                        alreadyJoined ->
                            Color.Gray

                        participantViewModel.hasPendingDonor ->
                            Color.LightGray

                        !canDonate ->
                            Color.LightGray

                        else ->
                            Color(0xFFC62828)
                    }
                )
            ) {

                when {

                    isLoading -> {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    }

                    isCompleted -> {

                        Text(
                            text = "Donor Selesai",
                            color = Color.White
                        )
                    }

                    isRejected -> {

                        Text(
                            text = "Donor Ditolak",
                            color = Color.White
                        )
                    }

                    alreadyJoined -> {

                        Text(
                            text = "Sudah Terdaftar",
                            color = Color.White
                        )
                    }

                    participantViewModel.hasPendingDonor -> {

                        Text(
                            text = "Donor Lain Sedang Diproses",
                            color = Color.White
                        )
                    }

                    !canDonate -> {

                        Text(
                            text = "Tunggu $remainingDays Hari Lagi",
                            color = Color.White
                        )
                    }

                    else -> {

                        Text(
                            text = "Donor Sekarang",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }


                }
            }
        }
    }


@Composable
fun RequestInfoRow(
    icon: @Composable (() -> Unit),
    title: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {

        icon()

        Spacer(modifier = Modifier.width(10.dp))

        Column {

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}