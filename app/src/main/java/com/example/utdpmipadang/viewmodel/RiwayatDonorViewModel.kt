package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.HistoryItem
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class RiwayatDonorViewModel : ViewModel() {

    var historyList by mutableStateOf<List<HistoryItem>>(emptyList())
        private set

    fun loadHistory(userCode: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getDonationHistory(userCode)

                if (response.status == "success") {
                    historyList = response.data
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}