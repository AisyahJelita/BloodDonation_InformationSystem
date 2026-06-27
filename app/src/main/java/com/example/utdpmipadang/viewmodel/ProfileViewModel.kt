package com.example.utdpmipadang.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UpdateProfileRequest
import com.example.utdpmipadang.data.repository.ProfileRepository
import com.example.utdpmipadang.utils.FileUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileViewModel : ViewModel() {

    // 🔥 STATE PROFILE
    private val _profile = MutableStateFlow<com.example.utdpmipadang.data.remote.ProfileData?>(null)
    val profile: StateFlow<com.example.utdpmipadang.data.remote.ProfileData?> = _profile

    // 🔥 LOADING
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // 🔥 MESSAGE
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val repository = ProfileRepository()
    // ===============================
    // 🔥 LOAD PROFILE
    // ===============================
    fun loadProfile(userCode: String) {

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getProfile(userCode)

                if (response.status == "success") {
                    _profile.value = response.data
                }

            } catch (e: Exception) {
                _message.value = "Gagal load profile"
            }
        }
    }

    // ===============================
    // 🔥 UPDATE PROFILE (FIX UTAMA)
    // ===============================
    fun updateProfile(request: UpdateProfileRequest, onResult: (Boolean) -> Unit) {

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val response = RetrofitInstance.api.updateProfile(request)

                if (response.status == "success") {
                    _message.value = "Profile berhasil di update"
                    onResult(true)
                } else {
                    _message.value = response.message
                    onResult(false)
                }

            } catch (e: Exception) {

                _message.value = "Server tidak merespon"
                onResult(false)

            } finally {

                _isLoading.value = false
            }
        }
    }

    // ===============================
    // 🔥 UPLOAD FOTO
    // ===============================
    fun uploadPhoto(context: Context, uri: Uri, userCode: String) {

        viewModelScope.launch {

            val success = repository.uploadPhoto(context, uri, userCode)

            if (success) {
                loadProfile(userCode)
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