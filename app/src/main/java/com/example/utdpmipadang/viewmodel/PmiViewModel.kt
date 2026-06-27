package com.example.utdpmipadang.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.ApproveRequest
import com.example.utdpmipadang.data.remote.BloodStockHistory

import com.example.utdpmipadang.data.remote.CreateEventRequest
import com.example.utdpmipadang.data.remote.CreateUrgentRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UpdateStockRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PmiViewModel : ViewModel() {

    private val _stockHistory = MutableStateFlow<List<BloodStockHistory>>(emptyList())
    val stockHistory = _stockHistory.asStateFlow()

    fun updateStock(
        bloodType: String,
        stock: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {

                val request = UpdateStockRequest(

                    blood_type = bloodType,

                    amount = stock,

                    action = "add",

                    handled_by = "PMI",

                    reason = null
                )

                val response = RetrofitInstance.api.updateBloodStock(request)

                if (response.status == "success") {
                    Log.d("PMI", "Stock berhasil diupdate")
                    onSuccess()
                } else {
                    onError(response.message ?: "Gagal update")
                }

            } catch (e: Exception) {
                Log.e("PMI", "Error: ${e.message}")
                onError(e.message ?: "Error")
            }
        }
    }
    fun createEvent(

        title: String,

        location: String,

        startDateTime: String,

        endDateTime: String,

        description: String,

        createdBy: String,

        onSuccess: () -> Unit,

        onError: (String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val request = CreateEventRequest(

                    title = title,

                    location = location,

                    description = description,

                    start_datetime = startDateTime,

                    end_datetime = endDateTime,

                    created_by = createdBy
                )

                val response =
                    RetrofitInstance.api
                        .createEvent(request)

                if (response.status == "success") {

                    onSuccess()

                } else {

                    onError(
                        response.message ?: "Gagal"
                    )
                }

            } catch (e: Exception) {

                onError(
                    e.message ?: "Error"
                )
            }
        }
    }
    fun createUrgent(
        bloodType: String,
        location: String,
        message: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.createUrgentRequest(
                    CreateUrgentRequest(bloodType, location, message)
                )

                if (response.status == "success") onSuccess()
                else onError(response.message ?: "Gagal")

                Log.d(
                    "REQUEST_DEBUG",
                    response.toString()
                )

            } catch (e: Exception) {
                onError(e.message ?: "Error")
            }
        }
    }


}