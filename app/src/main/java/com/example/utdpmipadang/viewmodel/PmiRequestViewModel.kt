package com.example.utdpmipadang.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.ApproveRequest
import com.example.utdpmipadang.data.remote.BloodStock
import com.example.utdpmipadang.data.remote.RejectRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UrgentRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.utdpmipadang.data.remote.PMIHistoryItem

class PmiRequestViewModel : ViewModel() {

    // =========================
    // 🔥 URGENT REQUEST
    // =========================

    var urgentList by mutableStateOf<List<UrgentRequest>>(emptyList())
        private set

    var currentStatus by mutableStateOf("")
        private set

    var searchQuery by mutableStateOf("")
        private set



    // =========================
    // 🩸 BLOOD STOCK
    // =========================

    var bloodStockList by mutableStateOf<List<BloodStock>>(emptyList())
        private set

    // =========================
    // 📜 HISTORY
    // =========================

    var historyList by mutableStateOf<List<PMIHistoryItem>>(emptyList())
        private set

    // =========================
    // 🔍 FILTERED LIST
    // =========================

    val filteredList: List<UrgentRequest>
        get() = urgentList.filter { item ->

            item.patient_name.contains(
                searchQuery,
                ignoreCase = true
            ) ||

                    item.location.contains(
                        searchQuery,
                        ignoreCase = true
                    )
        }
    // =========================
    // 📥 LOAD URGENT REQUEST
    // =========================

    fun loadUrgent(status: String) {

        viewModelScope.launch {

            try {

                currentStatus = status

                val response =
                    RetrofitInstance.api
                        .getUrgentRequests(status)

                if (response.status == "success") {

                    Log.d(
                        "BERHASIL_DEBUG",
                        response.data.toString()
                    )

                    urgentList = response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    // =========================
    // 🔍 SEARCH
    // =========================

    fun onSearch(query: String) {
        searchQuery = query
    }

    // =========================
    // ✅ APPROVE REQUEST
    // =========================

    fun approve(
        id: Int,
        petugas: String,
        onResult: (Boolean) -> Unit
    ) {

        viewModelScope.launch {

            try {

                Log.d("PMI", "Approve request id=$id")

                val response =
                    RetrofitInstance.api.approveUrgent(

                        ApproveRequest(
                            id = id,
                            handled_by = petugas,
                            handled_at = getCurrentTime()
                        )
                    )

                Log.d("PMI", "Response = $response")

                if (response.status == "success") {

                    urgentList = urgentList.filter {
                        it.id != id
                    }

                    onResult(true)

                } else {

                    onResult(false)
                }

            } catch (e: Exception) {

                e.printStackTrace()

                Log.e(
                    "PMI_ERROR",
                    e.message ?: "Unknown error"
                )

                onResult(false)
            }
        }
    }

    // =========================
    // ❌ REJECT REQUEST
    // =========================

    fun reject(
        id: Int,
        reason: String,
        petugas: String,
        onResult: (Boolean) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.rejectUrgent(

                        RejectRequest(
                            id = id,
                            reason = reason,
                            handled_by = petugas,
                            handled_at = getCurrentTime()
                        )
                    )

                if (response.status == "success") {

                    urgentList = urgentList.filter {
                        it.id != id
                    }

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

    // =========================
    // 🩸 LOAD BLOOD STOCK
    // =========================

    fun loadBloodStock() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getBloodStock()

                if (response.status == "success") {

                    bloodStockList = response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    // =========================
    // 📜 LOAD HISTORY
    // =========================

    fun loadHistory() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getPMIHistory()

                if (
                    response.status ==
                    "success"
                ) {

                    historyList =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    // =========================
    // 🕒 CURRENT TIME
    // =========================

    private fun getCurrentTime(): String {

        return SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(Date())
    }

    // =========================
    // ✅ COMPLETE REQUEST
    // =========================

    fun completeRequest(requestId: Int) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .completeRequest(
                            requestId
                        )

                if (response.status == "success") {

                    // 🔥 REFRESH LIST
                    loadUrgent("")
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }


}