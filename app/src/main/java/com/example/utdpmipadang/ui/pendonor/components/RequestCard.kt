package com.example.utdpmipadang.ui.pendonor.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.model.BloodRequest

@Composable
fun RequestCard(request: BloodRequest) {

    val context = LocalContext.current
    val isUrgent = request.status == "URGENT"

    val bgColor = if (isUrgent) Color(0xFFFFEBEE) else Color(0xFFF5F5F5)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = request.patient_name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Golongan Darah: ${request.bloodtype}")
            Text("Rumah Sakit: ${request.location}")
            Text("Jumlah: ${request.amount} kantong")

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = request.message, color = Color.Gray)

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = request.status,
                color = if (isUrgent) Color.Red else Color.Gray,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    try {
                        val message =
                            "Halo, saya ingin mendonor darah untuk ${request.patient_name} (${request.bloodtype})"

                        val url =
                            "https://wa.me/${request.contact}?text=${Uri.encode(message)}"

                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)

                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Tidak dapat membuka WhatsApp",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC62828)
                )
            ) {
                Text("Saya Siap Donor", color = Color.White)
            }
        }
    }
}