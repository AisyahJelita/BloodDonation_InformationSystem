package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.model.DonorSchedule

@Composable
fun ScheduleCard(

    schedule: DonorSchedule,

    hasPendingDonor: Boolean,

    canDonateRoutine: Boolean,

    remainingDays: Int,

    onDonateNow: () -> Unit

) {

    val badgeColor =
        if (schedule.type == "EVENT")
            Color(0xFF1565C0)
        else
            Color(0xFF2E7D32)

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )

    ) {

        Column(

            modifier = Modifier
                .background(Color.White)
                .padding(16.dp)

        ) {

            // ================= HEADER =================

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.SpaceBetween,

                verticalAlignment = Alignment.CenterVertically

            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector = Icons.Default.Event,

                        contentDescription = null,

                        tint = Color(0xFFC62828)

                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(

                        text = schedule.title,

                        style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.Bold

                    )
                }

                Surface(

                    color = badgeColor,

                    shape = RoundedCornerShape(50)

                ) {

                    Text(

                        text = schedule.type,

                        color = Color.White,

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        )

                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= DETAIL =================

            ScheduleInfoRow(
                label = "Lokasi",
                value = schedule.location
            )

            Spacer(modifier = Modifier.height(4.dp))

            ScheduleInfoRow(
                label = "Mulai",
                value = schedule.startDate
            )

            Spacer(modifier = Modifier.height(4.dp))

            ScheduleInfoRow(
                label = "Selesai",
                value = schedule.endDate
            )

            Spacer(modifier = Modifier.height(4.dp))

            ScheduleInfoRow(
                label = "Deskripsi",
                value = schedule.description
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ================= BUTTON =================

            Button(

                onClick = onDonateNow,

                enabled =
                    !schedule.isRegistered &&
                            !hasPendingDonor &&
                            canDonateRoutine,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(

                    containerColor =
                        if (
                            schedule.isRegistered ||
                            hasPendingDonor ||
                            !canDonateRoutine
                        )
                            Color.LightGray
                        else
                            Color(0xFFC62828)

                )

            ) {

                Text(

                    text = when {

                        schedule.isRegistered ->
                            "Sudah Terdaftar"

                        hasPendingDonor ->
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

@Composable
fun ScheduleInfoRow(

    label: String,

    value: String

) {

    Row {

        Text(

            text = label,

            modifier = Modifier.width(90.dp),

            color = Color.Gray

        )

        Text(": ")

        Text(value)
    }
}