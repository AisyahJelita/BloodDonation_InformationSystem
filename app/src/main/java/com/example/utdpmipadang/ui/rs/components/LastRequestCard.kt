package com.example.utdpmipadang.ui.rumah_sakit.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.components.RequestInfoRow

@Composable
fun LastRequestCard(

    patientName: String,

    bloodType: String,

    amount: String,

    status: String

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp)

        ) {

            Text(

                text = "Request Terakhir",

                style =
                    MaterialTheme.typography
                        .titleMedium,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            RequestInfoRow(
                "Pasien",
                patientName
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            RequestInfoRow(
                "Golongan",
                bloodType
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            RequestInfoRow(
                "Jumlah",
                amount
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            RequestInfoRow(
                "Status",
                status
            )
        }
    }
}

@Composable
private fun RequestInfoRow(

    label: String,

    value: String

) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(

            text = label,

            modifier = Modifier.width(80.dp),

            color = Color.Gray
        )

        Text(": ")

        Text(
            text = value,
            fontWeight = FontWeight.Medium
        )
    }
}