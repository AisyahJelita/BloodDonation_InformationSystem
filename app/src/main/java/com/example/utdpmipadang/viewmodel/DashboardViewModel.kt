package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.DashboardData
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    // =========================
    // 🔥 DASHBOARD DATA
    // =========================

    var dashboardData by mutableStateOf<DashboardData?>(null)
        private set

    // =========================
    // 🔥 USER BLOOD TYPE
    // =========================

    var userBloodType by mutableStateOf("-")
        private set

    // =========================
    // 🔥 LOAD DASHBOARD
    // =========================

    fun loadDashboard(userCode: String) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getDashboard(userCode)

                if (response.status == "success") {

                    dashboardData = response.data

                    // 🔥 AMBIL GOLONGAN DARAH USER
                    userBloodType =
                        response.data
                            ?.profile
                            ?.bloodType
                            ?: "-"
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}