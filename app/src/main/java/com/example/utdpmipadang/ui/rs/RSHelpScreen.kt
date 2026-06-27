package com.example.utdpmipadang.ui.rs

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun RSHelpScreen(
    navController: NavController
) {

    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFC62828),
                            Color(0xFFE53935)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        null,
                        tint = Color.White
                    )
                }

                Text(
                    text = "Help & Support",
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.width(48.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Panduan Permintaan Darah",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text("1. Buka menu Permintaan Darah")
                    Text("2. Lengkapi data pasien")
                    Text("3. Pilih golongan darah")
                    Text("4. Tentukan jumlah kantong")
                    Text("5. Kirim permintaan")
                }
            }

            Text(
                "Status Permintaan",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text("🟡 Pending")
                    Text("Menunggu verifikasi PMI")

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text("🟢 Disetujui")
                    Text("Permintaan diterima PMI")

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text("🔴 Ditolak")
                    Text("Permintaan tidak dapat dipenuhi")
                }
            }

            Text(
                "Kontak PMI",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text("📞 Telepon PMI")
                    Text(
                        "0751-XXXXXX",
                        color = Color.Gray
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text("📧 Email PMI")
                    Text(
                        "pmi@padang.go.id",
                        color = Color.Gray
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),


                onClick = {

                    val intent =
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(
                                "https://wa.me/628123456789"
                            )
                        )

                    context.startActivity(
                        intent
                    )
                }
            ) {

                Row(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Icon(
                        Icons.Default.Message,
                        contentDescription = null,
                        tint = Color(0xFFC62828)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(12.dp)
                    )

                    Text(
                        "Chat WhatsApp PMI"
                    )
                }
            }

            Card(
                shape =
                    RoundedCornerShape(12.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text(
                        "Tentang Aplikasi"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        "Sistem Informasi Donor Darah PMI Kota Padang"
                    )

                    Text(
                        "Versi 1.0",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}