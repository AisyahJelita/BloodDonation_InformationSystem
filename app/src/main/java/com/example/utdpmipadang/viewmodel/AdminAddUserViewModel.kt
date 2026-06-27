package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.*
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class AdminAddUserViewModel : ViewModel() {

    var roleList by mutableStateOf<List<Role>>(emptyList())
        private set

    fun loadRoles() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api.getRoles()

                if (response.status == "success") {

                    roleList = response.data
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    fun createUser(

        request: AdminCreateUserRequest,

        onResult: (Boolean, String) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .createUser(request)

                onResult(

                    response.status == "success",

                    response.message

                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Error"
                )
            }
        }
    }
}