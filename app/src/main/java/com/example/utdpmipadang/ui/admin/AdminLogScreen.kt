package com.example.utdpmipadang.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.utdpmipadang.utils.PdfExporter
import com.example.utdpmipadang.utils.PdfReportGenerator
import com.example.utdpmipadang.viewmodel.AdminUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLogScreen(
    navController: NavController
) {

    val viewModel: AdminUserViewModel = viewModel()

    val context = LocalContext.current

    val logList = viewModel.logList

    LaunchedEffect(Unit) {
        viewModel.loadLogs()
    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text("Laporan Aktivitas Admin")
                }
            )
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    if (logList.isEmpty()) {

                        Toast.makeText(
                            context,
                            "Belum ada data laporan",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@FloatingActionButton
                    }

                    val file = PdfReportGenerator
                        .generateAdminLogPdf(
                            context,
                            logList
                        )

                    PdfExporter.sharePdf(
                        context,
                        file
                    )
                }

            ) {

                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Export PDF"
                )
            }
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            items(logList) { log ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = log.action ?: "-",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = log.description ?: "-"
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = log.created_at ?: "-",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}