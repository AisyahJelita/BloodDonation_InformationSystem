package com.example.utdpmipadang.ui.rs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.utils.SessionManager
import com.example.utdpmipadang.viewmodel.RSHistoryViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RSHistoryScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val session = remember {
        SessionManager(context)
    }

    val viewModel: RSHistoryViewModel =
        viewModel()

    LaunchedEffect(Unit) {

        session.getUserCode()?.let {

            viewModel.loadHistory(it)
        }
    }

    Scaffold(

        topBar = {

            CenterAlignedTopAppBar(

                title = {

                    Text("Riwayat Rumah Sakit")
                }
            )
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    val pdfFile =

                        PdfReportGenerator
                            .generateRSHistoryPdf(

                                context = context,

                                hospitalName =
                                    session.getUserName()
                                        ?: "Rumah Sakit",

                                requests =
                                    viewModel.requestHistory,

                                distributions =
                                    viewModel.distributionHistory
                            )

                    PdfExporter.sharePdf(
                        context,
                        pdfFile
                    )
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.PictureAsPdf,
                    contentDescription = null
                )
            }
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding =
                PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            item {

                Text(

                    text = "Riwayat Permintaan Darah",

                    style =
                        MaterialTheme.typography.titleLarge
                )
            }

            items(
                viewModel.requestHistory
            ) { item ->

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                    ) {

                        Text(

                            text = item.patient_name,

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.Bold
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        HistoryRow(
                            "Golongan Darah",
                            item.blood_type
                        )

                        HistoryRow(
                            "Jumlah Kantong",
                            item.amount.toString()
                        )

                        HistoryRow(
                            "Status",
                            item.status.replaceFirstChar {
                                it.uppercase()
                            }
                        )
                    }
                }

            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(

                    text = "Riwayat Distribusi Darah",

                    style =
                        MaterialTheme.typography.titleLarge
                )
            }

            items(
                viewModel.distributionHistory
            ) { item ->

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)

                    ) {

                        Text(

                            text = "Distribusi Darah",

                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        HistoryRow(
                            "Golongan Darah",
                            item.blood_type
                        )

                        HistoryRow(
                            "Jumlah Kantong",
                            item.amount.toString()
                        )

                        HistoryRow(
                            "Status",
                            item.status
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRow(

    label: String,

    value: String

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Text(

            text = label,

            modifier = Modifier.width(120.dp),

            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            ":"
        )

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        Text(

            text = value,

            style =
                MaterialTheme.typography.bodyMedium
        )
    }

    Spacer(
        modifier = Modifier.height(6.dp)
    )
}