package com.example.utdpmipadang.ui.pmi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.PmiRequestViewModel

@Composable
fun PMIUrgentScreen(navController: NavController) {

    val viewModel: PmiRequestViewModel = viewModel()
    val requests = viewModel.filteredList

    val context = LocalContext.current
    val session = SessionManager(context)

    var petugas by remember { mutableStateOf("") }

    var showRejectDialog by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf(0) }
    var rejectReason by remember { mutableStateOf("") }

    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        "Pending",
        "Approved",
        "Rejected"
    )

    val statusMap = listOf(
        "pending",
        "approved",
        "rejected"
    )

    var search by remember { mutableStateOf("") }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // =========================
    // 🔥 LOAD DATA
    // =========================
    LaunchedEffect(Unit) {

        viewModel.loadUrgent("pending")

        petugas = session.getUserName()
            ?: "Petugas PMI"
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {

            // =========================
            // 🔴 HEADER
            // =========================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(20.dp)
            ) {

                Text(
                    text = "Kelola Request Darah",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Approve atau reject permintaan darah rumah sakit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            // =========================
            // 🔍 SEARCH
            // =========================
            OutlinedTextField(
                value = search,
                onValueChange = {

                    search = it
                    viewModel.onSearch(it)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),

                placeholder = {
                    Text("Cari pasien / rumah sakit...")
                },

                shape = RoundedCornerShape(16.dp),

                singleLine = true
            )

            // =========================
            // 🔥 TAB
            // =========================
            TabRow(
                selectedTabIndex = selectedTab
            ) {

                tabs.forEachIndexed { index, title ->

                    Tab(
                        selected = selectedTab == index,

                        onClick = {

                            selectedTab = index

                            viewModel.loadUrgent(
                                statusMap[index]
                            )
                        },

                        text = {
                            Text(title)
                        }
                    )
                }
            }

            // =========================
            // 📋 LIST REQUEST
            // =========================
            LazyColumn(
                modifier = Modifier.fillMaxSize(),

                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 100.dp
                ),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(requests) { item ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(22.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        elevation = CardDefaults.cardElevation(5.dp)
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {

                            // =========================
                            // 🔴 HEADER CARD
                            // =========================
                            Row(
                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Column {

                                    Text(
                                        text = item.patient_name,

                                        style =
                                            MaterialTheme.typography.titleMedium,

                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(2.dp)
                                    )

                                    Text(
                                        text = item.doctor_name ?: "-",

                                        style =
                                            MaterialTheme.typography.bodySmall,

                                        color = Color.Gray
                                    )
                                }

                                Text(
                                    text = item.created_at ?: "-",

                                    style =
                                        MaterialTheme.typography.bodySmall,

                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // =========================
                            // 📋 INFO
                            // =========================
                            InfoRow(
                                "Golongan",
                                item.blood_type
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Jumlah",
                                "${item.amount} kantong"
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Rumah Sakit",
                                item.location
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Pengaju",
                                item.request_by ?: "-"
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Kebutuhan",
                                item.purpose ?: "-"
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Kontak",
                                item.contact ?: "-"
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            InfoRow(
                                "Catatan",
                                item.message ?: "-"
                            )

                            // =========================
                            // 🔥 ACTION BUTTON
                            // =========================
                            if (viewModel.currentStatus == "pending") {

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),

                                    horizontalArrangement =
                                        Arrangement.spacedBy(10.dp)
                                ) {

                                    // ✅ APPROVE
                                    Button(
                                        onClick = {

                                            viewModel.approve(
                                                id = item.id,
                                                petugas = petugas
                                            ) {

                                                viewModel.loadUrgent(
                                                    "pending"
                                                )
                                            }
                                        },

                                        modifier = Modifier.weight(1f),

                                        colors =
                                            ButtonDefaults.buttonColors(
                                                containerColor =
                                                    Color(0xFF2E7D32)
                                            ),

                                        shape = RoundedCornerShape(14.dp)
                                    ) {

                                        Text("Approve")
                                    }

                                    // ❌ REJECT
                                    Button(
                                        onClick = {

                                            selectedId = item.id
                                            showRejectDialog = true
                                        },

                                        modifier = Modifier.weight(1f),

                                        colors =
                                            ButtonDefaults.buttonColors(
                                                containerColor =
                                                    Color(0xFFD32F2F)
                                            ),

                                        shape = RoundedCornerShape(14.dp)
                                    ) {

                                        Text("Reject")
                                    }
                                }
                            }

                            // =========================
                            // 📜 HISTORY ACTION
                            // =========================
                            if (viewModel.currentStatus != "pending") {

                                Spacer(modifier = Modifier.height(14.dp))

                                HorizontalDivider()

                                Spacer(modifier = Modifier.height(12.dp))

                                InfoRow(
                                    "Petugas",
                                    item.handled_by ?: "-"
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                InfoRow(
                                    "Waktu",
                                    item.handled_at ?: "-"
                                )

                                // ❌ ALASAN REJECT
                                if (item.status == "rejected") {

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    InfoRow(
                                        "Alasan",
                                        item.reject_reason ?: "-"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================
    // ❌ DIALOG REJECT
    // =========================
    if (showRejectDialog) {

        AlertDialog(
            onDismissRequest = {
                showRejectDialog = false
            },

            title = {
                Text("Alasan Penolakan")
            },

            text = {

                OutlinedTextField(
                    value = rejectReason,

                    onValueChange = {
                        rejectReason = it
                    },

                    placeholder = {
                        Text("Masukkan alasan...")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp)
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.reject(
                            id = selectedId,
                            reason = rejectReason,
                            petugas = petugas
                        ) {

                            viewModel.loadUrgent("pending")
                        }

                        showRejectDialog = false
                        rejectReason = ""
                    }
                ) {

                    Text("Kirim")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRejectDialog = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,

            modifier = Modifier.width(110.dp),

            style = MaterialTheme.typography.bodyMedium,

            color = Color.Gray
        )

        Text(
            text = ":",

            modifier = Modifier.padding(end = 6.dp),

            color = Color.Gray
        )

        Text(
            text = value,

            style = MaterialTheme.typography.bodyMedium,

            color = Color.Black
        )
    }
}