package com.example.utdpmipadang.ui.pendonor

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

@Composable
fun HelpScreen(navController: NavController) {

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // 🔴 HEADER
        item {
            Text(
                "Help & Support",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFC62828)
            )
        }

        // ❓ FAQ
        item {
            SectionTitle("FAQ")
        }

        item {
            FAQItem("Apa itu donor darah?", "Donor darah adalah kegiatan menyumbangkan darah untuk membantu orang lain.")
        }

        item {
            FAQItem("Syarat donor?", "Minimal umur 17 tahun, sehat, dan tidak sedang sakit.")
        }

        item {
            FAQItem("Jarak donor?", "Minimal 2-3 bulan dari donor terakhir.")
        }

        // 📞 KONTAK PMI
        item {
            SectionTitle("Kontak PMI")
        }

        item {
            SupportItem(
                icon = Icons.Default.Phone,
                title = "Hubungi PMI",
                subtitle = "Telepon langsung"
            ) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:0751123456")
                context.startActivity(intent)
            }
        }

        item {
            SupportItem(
                icon = Icons.Default.Message,
                title = "WhatsApp PMI",
                subtitle = "Chat langsung"
            ) {
                val url = "https://wa.me/628123456789"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            }
        }

        // 📘 PANDUAN
        item {
            SectionTitle("Panduan")
        }

        item {
            FAQItem("Cara menggunakan aplikasi", "Gunakan menu dashboard untuk navigasi fitur utama.")
        }

        // 🐞 REPORT
        item {
            SectionTitle("Laporkan Masalah")
        }

        item {
            SupportItem(
                icon = Icons.Default.BugReport,
                title = "Laporkan Bug",
                subtitle = "Kirim keluhan"
            ) {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:support@pmi.com")
                    putExtra(Intent.EXTRA_SUBJECT, "Laporan Bug Aplikasi")
                }
                context.startActivity(intent)
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFFC62828)
    )
}

@Composable
fun FAQItem(question: String, answer: String) {

    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(question)

            if (expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(answer, color = Color.Gray)
            }
        }
    }
}

@Composable
fun SupportItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFC62828)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(title)
                Text(subtitle, color = Color.Gray)
            }
        }
    }
}