package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.BloodDistribution
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UrgentRequest
import kotlinx.coroutines.launch

class RSHistoryViewModel : ViewModel() {

    var requestHistory by mutableStateOf<List<UrgentRequest>>(
        emptyList()
    )
        private set

    var distributionHistory by mutableStateOf<List<BloodDistribution>>(
        emptyList()
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun loadHistory(
        hospitalCode: String
    ) {

        viewModelScope.launch {

            try {

                isLoading = true

                val response =
                    RetrofitInstance.api
                        .getRSHistory(
                            hospitalCode
                        )

                if (
                    response.status ==
                    "success"
                ) {

                    requestHistory =
                        response.requests

                    distributionHistory =
                        response.distributions
                }

            } catch (e: Exception) {

                e.printStackTrace()

            } finally {

                isLoading = false
            }
        }
    }
}