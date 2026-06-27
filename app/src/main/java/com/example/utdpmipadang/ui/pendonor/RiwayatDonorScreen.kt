package com.example.utdpmipadang.ui.pendonor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.utdpmipadang.data.remote.HistoryItem
import com.example.utdpmipadang.ui.pendonor.components.AnimatedItem
import com.example.utdpmipadang.ui.pendonor.components.HistoryCardWithIcon
import com.example.utdpmipadang.ui.pendonor.model.DonorHistory
import kotlin.collections.groupBy
import com.example.utdpmipadang.viewmodel.RiwayatDonorViewModel
import com.example.utdpmipadang.utils.SessionManager

@Composable
fun RiwayatDonorScreen() {

    val context = LocalContext.current
    val session = SessionManager(context)

    val viewModel: RiwayatDonorViewModel = viewModel()
    val historyApi = viewModel.historyList

    // 🔥 LOAD DATA
    LaunchedEffect(Unit) {
        session.getUserCode()?.let {
            viewModel.loadHistory(it)
        }
    }

    // 🔥 CONVERT API → UI MODEL (BIAR DESAIN TETAP)
    val historyList = historyApi.map { item: HistoryItem ->

        val date = item.date.substring(0, 10) // ambil tanggal saja

        // 🔥 FORMAT BULAN (untuk grouping)
        val monthNumber = item.date.substring(5, 7)

        val monthText = when (monthNumber) {
            "01" -> "Januari"
            "02" -> "Februari"
            "03" -> "Maret"
            "04" -> "April"
            "05" -> "Mei"
            "06" -> "Juni"
            "07" -> "Juli"
            "08" -> "Agustus"
            "09" -> "September"
            "10" -> "Oktober"
            "11" -> "November"
            "12" -> "Desember"
            else -> "-"
        }

        DonorHistory(
            date = date,
            location = item.location,
            status = item.status,
            month = "$monthText ${item.date.substring(0, 4)}"
        )
    }

    val grouped = historyList.groupBy { it.month }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .padding(16.dp)
    ) {

        // ===== HEADER =====
        Text(
            text = "Riwayat Donor",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (historyList.isEmpty()) {

            Text(
                text = "Belum ada riwayat donor",
                color = Color.Gray
            )

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                grouped.forEach { (month, itemsList) ->

                    item {
                        Text(
                            text = month,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                    }

                    items(itemsList) { history ->

                        AnimatedItem {
                            HistoryCardWithIcon(history)
                        }
                    }
                }
            }
        }
    }
}