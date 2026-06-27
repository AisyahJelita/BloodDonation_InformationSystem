package com.example.utdpmipadang.ui.rumah_sakit.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RequestStatusCard(
    bloodType: String,
    amount: Int,
    status: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Gol. $bloodType - $amount Kantong",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = status,
                color = when (status) {
                    "Disetujui" -> Color(0xFF2E7D32)
                    "Ditolak" -> Color(0xFFC62828)
                    else -> Color(0xFFF9A825)
                },
                fontSize = 13.sp
            )
        }
    }
}
