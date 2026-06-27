package com.example.utdpmipadang.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.utdpmipadang.data.repository.ProfileRepository


class PMIProfileViewModel : ViewModel() {

    private val _profile = MutableStateFlow<PmiProfile?>(null)
    val profile: StateFlow<PmiProfile?> = _profile

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount

    private val _stats = MutableStateFlow<DashboardStats?>(null)
    val stats: StateFlow<DashboardStats?> = _stats

    private val _chartData = MutableStateFlow<List<ChartItem>>(emptyList())
    val chartData: StateFlow<List<ChartItem>> = _chartData

    private val repository = ProfileRepository()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    // 🔥 LOAD PROFILE
    fun loadProfile(userCode: String) {
        viewModelScope.launch {
            try {
                val res = RetrofitInstance.api.getPmiProfile(IdRequest(userCode))
                Log.d("PMI_PROFILE", "RESULT: ${res.data}")
                if (res.status == "success") {
                    _profile.value = res.data
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 🔥 UPDATE PROFILE (FIXED)
    fun updateProfile(request: UpdateProfileRequest, callback: (Boolean) -> Unit) {

        viewModelScope.launch {

            _isLoading.value = true

            Log.d("PMI_UPDATE", "REQUEST: $request")

            try {
                val res = RetrofitInstance.api.updateProfile(request)

                if (res.status == "success") {

                    _profile.value = _profile.value?.copy(
                        name = request.name,
                        phone = request.phone,
                        address = request.address

                    )

                    _message.value = "Berhasil update profile"

                    loadProfile(request.user_code)

                    callback(true)

                } else {
                    _message.value = "Gagal update profile"
                    callback(false)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error: ${e.message}"
                callback(false)
            }

            _isLoading.value = false
        }
    }

    // 🔥 UPLOAD FOTO
    fun uploadPhoto(context: Context, uri: Uri, userCode: String) {

        viewModelScope.launch {

            val success = repository.uploadPhoto(context, uri, userCode)

            if (success) {
                loadProfile(userCode)
            }
        }
    }

    // 🔥 PENDING COUNT
    fun loadPendingCount() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getPendingCount()
                _pendingCount.value = response.count
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            try {
                val res = RetrofitInstance.api.getDashboardStats()
                if (res.status == "success") {
                    _stats.value = res.data
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadChart() {
        viewModelScope.launch {
            try {
                val res = RetrofitInstance.api.getChartData()
                if (res.status == "success") {
                    _chartData.value = res.data
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deletePhoto(userCode: String, callback: (Boolean) -> Unit) {

        viewModelScope.launch {

            val success = repository.deletePhoto(userCode)

            if (success) {
                loadProfile(userCode) // refresh UI
            }

            callback(success)
        }
    }


}