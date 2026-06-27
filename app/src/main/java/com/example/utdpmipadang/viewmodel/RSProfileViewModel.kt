package com.example.utdpmipadang.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.RSProfile
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.repository.ProfileRepository
import kotlinx.coroutines.launch
import androidx.compose.runtime.State
import com.example.utdpmipadang.data.remote.UpdateProfileRequest

class RSProfileViewModel : ViewModel() {

    private val repository =
        ProfileRepository()

    private val _isLoading =
        mutableStateOf(false)

    val isLoading: State<Boolean>
        get() = _isLoading

    private val _message =
        mutableStateOf("")

    val message: State<String>
        get() = _message

    var profile by mutableStateOf<RSProfile?>(
        null
    )
        private set


    fun loadProfile(
        userCode: String
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getRSProfile(
                            userCode
                        )

                if (
                    response.status ==
                    "success"
                ) {

                    profile =
                        response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    // 🔥 UPLOAD FOTO
    fun uploadPhoto(

        context: Context,

        uri: Uri,

        userCode: String

    ) {

        viewModelScope.launch {

            val success =
                repository.uploadPhoto(
                    context,
                    uri,
                    userCode
                )

            if (success) {

                loadProfile(
                    userCode
                )
            }
        }
    }

    // 🔥 HAPUS FOTO
    fun deletePhoto(

        userCode: String,

        callback: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            val success =
                repository.deletePhoto(
                    userCode
                )

            if (success) {

                loadProfile(
                    userCode
                )
            }

            callback(success)
        }
    }

    fun updateProfile(

        request: UpdateProfileRequest,

        callback: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val res =
                    RetrofitInstance.api
                        .updateProfile(
                            request
                        )

                if (
                    res.status ==
                    "success"
                ) {

                    profile =
                        profile?.copy(

                            name =
                                request.name,

                            phone =
                                request.phone,

                            address =
                                request.address
                        )

                    _message.value =
                        "Berhasil update profile"

                    loadProfile(
                        request.user_code
                    )

                    callback(true)

                } else {

                    _message.value =
                        "Gagal update profile"

                    callback(false)
                }

            } catch (e: Exception) {

                e.printStackTrace()

                _message.value =
                    e.message ?: "Error"

                callback(false)
            }

            _isLoading.value = false
        }
    }
}