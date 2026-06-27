package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.PmiDashboardData
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class PmiDashboardViewModel : ViewModel() {

    var dashboardData by mutableStateOf<PmiDashboardData?>(null)
        private set

    fun loadDashboard() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getPmiDashboard()
                if (response.status == "success") {
                    dashboardData = response.data
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}