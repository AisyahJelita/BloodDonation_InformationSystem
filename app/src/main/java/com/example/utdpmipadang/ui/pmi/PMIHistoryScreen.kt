package com.example.utdpmipadang.ui.pmi

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator
import com.example.utdpmipadang.viewmodel.PmiReportDetailViewModel
import com.example.utdpmipadang.viewmodel.PmiRequestViewModel

@Composable
fun PMIHistoryScreen() {

    val reportViewModel: PmiReportDetailViewModel = viewModel()
    val viewModel: PmiRequestViewModel = viewModel()
    val history = viewModel.historyList

    val context = LocalContext.current


    // 🔥 LOAD HISTORY
    LaunchedEffect(Unit) {
        viewModel.loadHistory()
        viewModel.loadBloodStock()
        reportViewModel.loadDistributions()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // 🔴 HEADER TANPA CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 20.dp,
                        bottom = 10.dp
                    )
            ) {

                Text(
                    text = "Riwayat Aksi PMI",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Semua aktivitas approve dan reject request darah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF757575)
                )
            }

            // 📋 LIST HISTORY
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = 90.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(history) { item ->

                    val statusColor = when (item.status.lowercase()) {

                        "approved",
                        "completed",
                        "add" -> Color(0xFF2E7D32)

                        "rejected",
                        "subtract" -> Color(0xFFD32F2F)

                        else -> Color(0xFFFF9800)
                    }

                    val icon = when (item.type.lowercase()) {

                        "request" -> "📄"

                        "distribution" -> "🚚"

                        "stock" -> "🩸"

                        else -> "📌"
                    }

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(22.dp),

                        colors = CardDefaults.cardColors(

                            containerColor = Color.White
                        ),

                        elevation = CardDefaults.cardElevation(
                            5.dp
                        )

                    ) {

                        Column(

                            modifier = Modifier.padding(18.dp)

                        ) {

                            Text(

                                text = "$icon ${item.title}",

                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(

                                text =
                                    item.description,

                                color =
                                    Color.DarkGray
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Surface(

                                color =
                                    statusColor.copy(
                                        alpha = 0.12f
                                    ),

                                shape =
                                    RoundedCornerShape(
                                        12.dp
                                    )

                            ) {

                                Text(

                                    text =
                                        item.status.uppercase(),

                                    color =
                                        statusColor,

                                    fontWeight =
                                        FontWeight.Bold,

                                    modifier =
                                        Modifier.padding(

                                            horizontal = 14.dp,

                                            vertical = 7.dp
                                        )
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            HistoryRow(

                                label = "Petugas",

                                value =
                                    item.handled_by
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            HistoryRow(

                                label = "Waktu",

                                value =
                                    item.created_at
                            )

                            if (
                                !item.reason.isNullOrBlank()
                            ) {

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                HistoryRow(

                                    label = "Alasan",

                                    value =
                                        item.reason,

                                    valueColor =
                                        Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }

        // 🔥 BUTTON DOWNLOAD
        Button(
            onClick = {

                if (history.isEmpty()) {

                    Toast.makeText(
                        context,
                        "Belum ada data",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    val file = PdfReportGenerator.generatePmiReportPdf(
                        context = context,
                        bloodStocks = viewModel.bloodStockList,
                        distributions = reportViewModel.distributions.value
                    )

                    PdfExporter.sharePdf(context, file)

                    Toast.makeText(
                        context,
                        "PDF berhasil dibuat",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD32F2F)
            )
        ) {

            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Download PDF",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HistoryRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black
) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            modifier = Modifier.width(80.dp),
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = ":",
            modifier = Modifier.padding(end = 8.dp),
            color = Color.Gray
        )

        Text(
            text = value,
            color = valueColor,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}