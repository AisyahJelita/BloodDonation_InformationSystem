package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.*
import kotlinx.coroutines.launch

class RSDistributionViewModel : ViewModel() {

    var pendingList by mutableStateOf<List<BloodDistribution>>(
        emptyList()
    )
        private set

    var completedList by mutableStateOf<List<BloodDistribution>>(
        emptyList()
    )
        private set

    var rejectedList by mutableStateOf<List<BloodDistribution>>(
        emptyList()
    )
        private set

    fun loadDistribution(

        status: String,

        hospitalCode: String

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getRSDistribution(
                            status,
                            hospitalCode
                        )
                println("STATUS = $status")
                println("HOSPITAL_CODE = $hospitalCode")
                println("RESPONSE = $response")

                if (
                    response.status ==
                    "success"
                ) {

                    when(status.lowercase()) {

                        "pending" -> {

                            pendingList =
                                response.data
                        }

                        "completed" -> {

                            completedList =
                                response.data
                        }

                        "rejected" -> {

                            rejectedList =
                                response.data
                        }
                    }
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun confirmDistribution(

        request: ConfirmDistributionRequest,

        onSuccess: () -> Unit

    ) {

        viewModelScope.launch {

            try {

                RetrofitInstance.api
                    .confirmDistribution(
                        request
                    )

                onSuccess()

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun rejectDistribution(

        request: RejectDistributionRequest,

        onSuccess: () -> Unit

    ) {

        viewModelScope.launch {

            try {

                RetrofitInstance.api
                    .rejectDistribution(
                        request
                    )

                onSuccess()

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}