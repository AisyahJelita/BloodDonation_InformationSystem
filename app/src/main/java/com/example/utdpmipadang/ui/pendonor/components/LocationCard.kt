package com.example.utdpmipadang.ui.pendonor.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utdpmipadang.ui.pendonor.model.DonorLocation

@Composable
fun LocationCard(location: DonorLocation) {

    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 🔴 ICON
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFC62828).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 📄 TEXT
            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = location.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                // ✨ SMOOTH DISTANCE
                Crossfade(targetState = location.distance, label = "") { distance ->
                    Text(
                        text = if (distance == "-- km") "Menghitung jarak..." else distance,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (distance == "-- km") Color.Gray else Color(0xFFC62828),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 🧭 NAVIGASI
            IconButton(
                onClick = {
                    val uri = Uri.parse(
                        "geo:${location.latitude},${location.longitude}?q=${Uri.encode(location.name)}"
                    )
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    intent.setPackage("com.google.android.apps.maps")
                    context.startActivity(intent)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "Navigasi",
                    tint = Color(0xFFC62828)
                )
            }
        }
    }
}