package com.example.utdpmipadang.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.ApproveRequest
import com.example.utdpmipadang.data.remote.RejectRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UrgentRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UrgentViewModel : ViewModel() {

    private val _requests = MutableStateFlow<List<UrgentRequest>>(emptyList())
    val requests: StateFlow<List<UrgentRequest>> = _requests

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private fun getCurrentTime(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }
    fun loadRequests() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = RetrofitInstance.api.getUrgentRequests("pending")
                if (res.status == "success") {
                    _requests.value = res.data
                }
            } catch (e: Exception) {
                _message.value = "Gagal load data"
            }
            _isLoading.value = false
        }
    }


    fun approve(id: Int, petugas: String) {
        viewModelScope.launch {
            try {
                val res = RetrofitInstance.api.approveUrgent(
                    ApproveRequest(
                        id, petugas,
                        handled_at = TODO()
                    )
                )

                if (res.status == "success") {
                    loadRequests()
                }
            } catch (e: Exception) {
                _message.value = "Gagal approve"
            }
        }
    }

    fun reject(id: Int, userCode: String, reason: String) {
        viewModelScope.launch {
            try {
                val res = RetrofitInstance.api.rejectUrgent(
                    RejectRequest(id, userCode, getCurrentTime(), reason)
                )

                if (res.status == "success") {
                    loadRequests()
                }
            } catch (e: Exception) {
                _message.value = "Gagal reject"
            }
        }
    }
}