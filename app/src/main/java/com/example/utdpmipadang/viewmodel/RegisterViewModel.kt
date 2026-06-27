package com.example.utdpmipadang.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.RegisterRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

class RegisterViewModel : ViewModel() {

    private val _message = mutableStateOf("")
    val message: State<String> = _message

    fun register(email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.register(
                    RegisterRequest(email, password)
                )

                _message.value = response.message

            } catch (e: Exception) {
                _message.value = "Terjadi kesalahan: ${e.message}"
            }
        }
    }
}