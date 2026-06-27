package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.model.DonorHistory

@Composable
fun HistoryCardWithIcon(history: DonorHistory) {

    val (icon, color) = when (history.status) {
        "Berhasil" -> Icons.Default.CheckCircle to Color(0xFF2E7D32)
        "Pending" -> Icons.Default.Schedule to Color(0xFFF9A825)
        else -> Icons.Default.Error to Color.Gray
    }

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        // 🔴 TIMELINE (UPGRADE)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color(0xFFC62828), CircleShape)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(90.dp)
                    .background(Color(0xFFE0E0E0))
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 💎 CARD MODERN
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier
                .fillMaxWidth()
        ) {

            Column(
                modifier = Modifier
                    .background(Color.White)
                    .padding(16.dp)
            ) {

                // ===== TOP ROW =====
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = history.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(color.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ===== LOKASI =====
                Text(
                    text = history.location,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ===== STATUS =====
                Text(
                    text = history.status,
                    color = color,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}