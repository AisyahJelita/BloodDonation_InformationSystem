package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.tween

data class UrgentSliderItem(
    val requestId: Int,
    val bloodType: String,
    val location: String,
    val isRegistered: Boolean = false
)

@Composable
fun UrgentRequestCard(
    requests: List<UrgentSliderItem>,
    lastDonorDate: Long,
    hasPendingDonor: Boolean,
    pendingDonorType: String?,
    onDonorClick: (Int) -> Unit
) {

    val pagerState = rememberPagerState(
        pageCount = { requests.size }
    )
    LaunchedEffect(Unit) {

        while (true) {

            kotlinx.coroutines.delay(3000)

            val nextPage =
                (pagerState.currentPage + 1) % requests.size

            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(800)
            )
        }
    }

    val now = System.currentTimeMillis()

    val daysPassed =
        ((now - lastDonorDate) /
                (1000 * 60 * 60 * 24)).toInt()

    val minDays = 60

    val remainingDays =
        (minDays - daysPassed)
            .coerceAtLeast(0)

    val canDonateAgain =
        lastDonorDate == 0L ||
                daysPassed >= minDays

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth()
    ) { page ->

        val item = requests[page]

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFC62828),
                                Color(0xFFEF5350)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {

                Text(
                    text = "🚨 Kebutuhan Mendesak",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Golongan ${item.bloodType}",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Lokasi: ${item.location}",
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(

                    onClick = {
                        onDonorClick(item.requestId)
                    },

                    enabled =
                        !hasPendingDonor &&
                        !item.isRegistered &&
                        canDonateAgain,

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        disabledContainerColor = Color.White.copy(alpha = 0.5f)
                    ),

                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(

                        text = when {

                            item.isRegistered ->

                                "Sudah Terdaftar"

                            hasPendingDonor &&
                                    pendingDonorType == "ROUTINE" ->

                                "Menunggu Verifikasi PMI"

                            hasPendingDonor ->

                                "Donor Lain Sedang Diproses"

                            lastDonorDate != 0L &&
                                    daysPassed < minDays ->

                                "Tunggu $remainingDays Hari Lagi"

                            else ->

                                "Donor Sekarang"
                        },

                        color = when {

                            !canDonateAgain ||
                                    hasPendingDonor ||
                                    item.isRegistered ->

                                Color.Gray

                            else ->

                                Color(0xFFC62828)
                        },

                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}