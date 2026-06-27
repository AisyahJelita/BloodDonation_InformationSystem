package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.CreateRSUrgentRequest
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.launch
import com.example.utdpmipadang.data.remote.UrgentRequest

class RSRequestViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var message by mutableStateOf("")
        private set

    var requestList by mutableStateOf<List<UrgentRequest>>(
        emptyList()
    )
        private set
    fun createRequest(

        request: CreateRSUrgentRequest,

        onSuccess: () -> Unit

    ) {

        viewModelScope.launch {

            isLoading = true

            try {

                val response =
                    RetrofitInstance.api
                        .createRSRequest(
                            request
                        )

                println("CREATE_RS_RESPONSE = $response")

                println("REQUEST_DATA = $request")

                message =
                    response.message

                if (
                    response.status ==
                    "success"
                ) {

                    loadRequests(
                        request.hospital_code
                    )

                    onSuccess()
                }

            } catch (e: Exception) {

                e.printStackTrace()

                println("CREATE_RS_ERROR_CLASS = ${e.javaClass.name}")

                println("CREATE_RS_ERROR_MESSAGE = ${e.message}")
            }
            isLoading = false
        }
    }

    fun loadRequests(
        hospitalCode: String
    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getRSRequests(
                            hospitalCode
                        )

                println("RS_RESPONSE = $response")

                if (
                    response.status ==
                    "success"
                ) {

                    requestList =
                        response.data

                    println(
                        "TOTAL DATA = ${response.data.size}"
                    )
                }

            } catch (e: Exception) {

                e.printStackTrace()

                println(
                    "ERROR RS = ${e.message}"
                )
            }
        }
    }
}