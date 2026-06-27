package com.example.utdpmipadang.viewmodel

import ReadyDistribution
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.BloodDistribution
import com.example.utdpmipadang.data.remote.CreateDistributionRequest
import com.example.utdpmipadang.data.remote.ManualDistributionRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UpdateDistributionRequest
import kotlinx.coroutines.launch


class DistributionViewModel : ViewModel() {

    // 🔥 LIST DISTRIBUSI
    var readyManualList by mutableStateOf<List<BloodDistribution>>(emptyList())
        private set

    var pendingDistributionList by mutableStateOf<List<BloodDistribution>>(emptyList())
        private set

    var completedDistributionList by mutableStateOf<List<BloodDistribution>>(emptyList())
        private set

    var rejectedDistributionList by mutableStateOf<List<BloodDistribution>>(
        emptyList()
    )
        private set

    // 🔥 STATUS TAB
    var currentStatus by mutableStateOf("distributed")
        private set

    var readyDistributionList by mutableStateOf<List<ReadyDistribution>>(emptyList())
        private set





    // =========================
    // 🔥 LOAD DISTRIBUTION
    // =========================

    fun loadDistribution(status: String) {

        viewModelScope.launch {

            try {

                currentStatus = status

                val response =
                    RetrofitInstance.api
                        .getDistribution(status)

                if (response.status == "success") {

                    when (status.lowercase()) {

                        "ready" -> {

                            readyManualList =
                                response.data
                        }

                        "pending" -> {

                            pendingDistributionList =
                                response.data
                        }

                        "completed" -> {

                            completedDistributionList =
                                response.data
                        }

                        "rejected" -> {

                            rejectedDistributionList =
                                response.data
                        }
                    }
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun createDistribution(

        requestId: Int,

        hospital: String,

        hospitalCode: String,

        bloodType: String,

        amount: Int,

        distributedBy: String,

        note: String = "",

        onResult: (Boolean) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .createDistribution(

                            CreateDistributionRequest(

                                request_id = requestId,

                                hospital_name = hospital,

                                hospital_code = hospitalCode,

                                blood_type = bloodType,

                                amount = amount,

                                distributed_by = distributedBy,

                                note = note
                            )
                        )

                if (response.status == "success") {

                    onResult(true)

                } else {

                    onResult(false)
                }

            } catch (e: Exception) {

                e.printStackTrace()

                onResult(false)
            }
        }
    }

    fun loadReadyDistribution() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getReadyDistribution()

                if (response.status == "success") {

                    readyDistributionList =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
    fun createManualDistribution(

        request: ManualDistributionRequest,

        onResult: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .createManualDistribution(
                            request
                        )

                onResult(
                    response.status == "success"
                )

            } catch (e: Exception) {

                e.printStackTrace()

                onResult(false)
            }
        }
    }
    fun updateDistributionStatus(

        id: Int,

        distributedBy: String,

        onResult: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .updateDistributionStatus(

                            UpdateDistributionRequest(

                                id = id,

                                distributed_by = distributedBy
                            )
                        )

                onResult(
                    response.status == "success"
                )

            } catch (e: Exception) {

                e.printStackTrace()

                onResult(false)
            }
        }
    }
}