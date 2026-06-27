package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DonorStatusCard(
    lastDonorDate: Long,
    bloodType: String,
    hasPendingDonor: Boolean,
    pendingDonorType: String?,
    onDonorNowClick: () -> Unit
) {

    var visible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        visible = true
    }

    val now = System.currentTimeMillis()

    val daysPassed =
        ((now - lastDonorDate) /
                (1000 * 60 * 60 * 24)).toInt()

    val minDays = 60

    val remainingDays =
        (minDays - daysPassed)
            .coerceAtLeast(0)

    val statusText = when {

        lastDonorDate == 0L ->
            "❌ Belum pernah donor"

        daysPassed >= minDays ->
            "✅ Sudah bisa donor"

        else ->
            "⏳ Tunggu $remainingDays Hari Lagi"
    }

    val lastDonorText = when {

        lastDonorDate == 0L ->
            "-"

        else ->
            "⏱️ Terakhir Donor: $daysPassed Hari yang Lalu"
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) +
                slideInVertically()
    ) {

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFC62828),
                                Color(0xFFEF5350)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "🩸 Status Donor",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = bloodType,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = statusText,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = lastDonorText,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(

                        onClick = {
                            onDonorNowClick()
                        },

                        enabled =
                            !hasPendingDonor &&
                                    (
                                            lastDonorDate == 0L ||
                                                    daysPassed >= minDays
                                            ),

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = Color.White,

                            contentColor = Color(0xFFC62828),

                            disabledContainerColor =
                                Color.White.copy(alpha = 0.4f),

                            disabledContentColor =
                                Color.Gray
                        )

                    ) {

                        Text(

                            text = when {

                                // Pending donor rutin
                                hasPendingDonor &&
                                        pendingDonorType == "ROUTINE" ->

                                    "Menunggu Verifikasi PMI"

                                // Pending donor event atau urgent
                                hasPendingDonor ->

                                    "Donor Lain Sedang Diproses"

                                // Belum pernah donor
                                lastDonorDate == 0L ->

                                    "Donor Sekarang"

                                // Sudah boleh donor lagi
                                daysPassed >= minDays ->

                                    "Donor Sekarang"

                                // Belum memenuhi 60 hari
                                else ->

                                    "Tunggu $remainingDays Hari Lagi"
                            }
                        )
                    }
                }
            }
        }
    }
}