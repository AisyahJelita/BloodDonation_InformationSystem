package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.BloodDistribution
import com.example.utdpmipadang.data.remote.BloodStock
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.StockHistory
import kotlinx.coroutines.launch

class PmiReportDetailViewModel : ViewModel() {

    // ==========================
    // Riwayat stok (untuk tampilan history)
    // ==========================
    var stockHistory =
        mutableStateOf<List<StockHistory>>(emptyList())

    // ==========================
    // Stok darah saat ini (untuk PDF)
    // ==========================
    var bloodStocks =
        mutableStateOf<List<BloodStock>>(emptyList())

    // ==========================
    // Distribusi darah
    // ==========================
    val distributions =
        mutableStateOf<List<BloodDistribution>>(emptyList())

    fun loadStockHistory() {

        viewModelScope.launch {

            val res =
                RetrofitInstance.api.getStockHistory()

            stockHistory.value =
                res.data
        }
    }

    fun loadBloodStocks() {

        viewModelScope.launch {

            val res =
                RetrofitInstance.api.getBloodStock()

            bloodStocks.value =
                res.data
        }
    }

    fun loadDistributions() {

        viewModelScope.launch {

            val res =
                RetrofitInstance.api.getDistribution(
                    "completed"
                )

            distributions.value =
                res.data
        }
    }
}