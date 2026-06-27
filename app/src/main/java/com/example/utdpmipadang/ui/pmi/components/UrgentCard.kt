package com.example.utdpmipadang.ui.pmi.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.data.remote.UrgentRequest

@Composable
fun UrgentCard(
    item: UrgentRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text("Pasien: ${item.patient_name ?: "-"}")
            Text("Golongan Darah: ${item.blood_type ?: "-"}")
            Text("Lokasi: ${item.location ?: "-"}")
            Text("Kontak: ${item.contact ?: "-"}")
            Text("Pesan: ${item.message ?: "-"}")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Approve")
                }

                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reject")
                }
            }
        }
    }
}