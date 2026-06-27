package com.example.utdpmipadang.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.DonorHistoryRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class DonorViewModel : ViewModel() {

    fun inputDonor(
        userCode: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {

                val request = DonorHistoryRequest(
                    user_code = userCode,
                    donor_date = getCurrentDateTime(),
                    location = "PMI Padang",
                    note = "Donor via aplikasi"
                )

                val response = RetrofitInstance.api.inputDonorHistory(request)

                if (response.status == "success") {
                    Log.d("DONOR", "Berhasil input donor")
                    onSuccess()
                } else {
                    onError(response.message ?: "Gagal")
                }

            } catch (e: Exception) {
                Log.e("DONOR", "Error: ${e.message}")
                onError(e.message ?: "Error")
            }
        }
    }

    // 🔥 helper waktu sekarang
    private fun getCurrentDateTime(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        return sdf.format(java.util.Date())
    }
}