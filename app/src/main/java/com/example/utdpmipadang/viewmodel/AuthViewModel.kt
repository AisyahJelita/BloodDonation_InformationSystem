package com.example.utdpmipadang.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.LoginRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _loginSuccess = mutableStateOf(false)
    val loginSuccess: State<Boolean> = _loginSuccess

    private val _errorMessage = mutableStateOf("")
    val errorMessage: State<String> = _errorMessage

    private val _roleId = mutableStateOf(0)
    val roleId: State<Int> = _roleId

    // 🔥 TAMBAH CONTEXT
    fun login(context: Context, email: String, password: String) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = ""

            try {

                Log.d("LOGIN_DEBUG", "Mulai login...")

                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.login(
                        LoginRequest(email, password)
                    )
                }

                Log.d("LOGIN_DEBUG", "Response: ${response.status}")

                if (response.status == "success") {

                    val user = response.data!!

                    Log.d(
                        "LOGIN_DEBUG",
                        "NAME = ${response.name}"
                    )

                    _roleId.value = user.role_id
                    _loginSuccess.value = true

                    // 🔥 SIMPAN SESSION
                    val session = SessionManager(context)
                    session.saveUser(user.user_code, user.role_id)


                    session.saveUserName(
                        response.name
                    )

                    Log.d("LOGIN_DEBUG", "Login berhasil | Role: ${_roleId.value}")
                    Log.d("LOGIN_DEBUG", "UserCode: ${user.user_code}")

                } else {

                    _errorMessage.value = response.message
                    Log.e("LOGIN_DEBUG", "Error: ${response.message}")
                }

            } catch (e: Exception) {

                _errorMessage.value = "Terjadi kesalahan: ${e.message}"
                Log.e("LOGIN_DEBUG", "Exception: ${e.message}")

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun resetLoginState() {
        _loginSuccess.value = false
    }
}