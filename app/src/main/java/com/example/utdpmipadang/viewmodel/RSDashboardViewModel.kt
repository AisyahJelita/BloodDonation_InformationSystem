package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.LastRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class RSDashboardViewModel : ViewModel() {

    var requestAktif by mutableStateOf(0)
        private set

    var menunggu by mutableStateOf(0)
        private set

    var lastRequest by mutableStateOf<LastRequest?>(null)
        private set

    fun loadDashboard(
        hospitalCode: String
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getRSDashboard(
                            hospitalCode
                        )

                if (
                    response.status ==
                    "success"
                ) {

                    requestAktif =
                        response.request_aktif

                    menunggu =
                        response.menunggu

                    lastRequest =
                        response.last_request
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}