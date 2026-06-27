package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.CreateEventRequest
import com.example.utdpmipadang.data.remote.DonorEvent
import com.example.utdpmipadang.data.remote.RetrofitInstance
import com.example.utdpmipadang.data.remote.UpdateEventRequest
import kotlinx.coroutines.launch

class EventViewModel : ViewModel() {

    // ============================================
    // 🔥 EVENT BERLANGSUNG
    // ============================================

    var ongoingEventList by mutableStateOf<List<DonorEvent>>(emptyList())
        private set

    // ============================================
    // 🔥 EVENT SELESAI
    // ============================================

    var completedEventList by mutableStateOf<List<DonorEvent>>(emptyList())
        private set

    // ============================================
    // 🔥 LOAD EVENT
    // ============================================

    fun loadEvents(status: String) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .getEvents(status)

                if (response.status == "success") {

                    when (status) {

                        "ongoing" -> {

                            ongoingEventList =
                                response.data
                        }

                        "completed" -> {

                            completedEventList =
                                response.data
                        }
                    }
                }

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }

    // ============================================
    // 🔥 CREATE EVENT
    // ============================================

    fun createEvent(

        request: CreateEventRequest,

        onResult: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .createEvent(request)

                onResult(
                    response.status == "success"
                )

            } catch (e: Exception) {

                e.printStackTrace()

                onResult(false)
            }
        }
    }

    // ============================================
    // 🔥 FINISH EVENT
    // ============================================

    fun finishEvent(

        id: Int,

        onResult: (Boolean) -> Unit

    ) {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitInstance.api
                        .updateEventStatus(

                            UpdateEventRequest(id)
                        )

                onResult(
                    response.status == "success"
                )

            } catch (e: Exception) {

                e.printStackTrace()

                onResult(false)
            }
        }
    }
}