package com.example.utdpmipadang.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utdpmipadang.data.remote.MarkReadRequest
import com.example.utdpmipadang.data.remote.NotificationData
import com.example.utdpmipadang.data.remote.RetrofitInstance
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {

    var notifList by mutableStateOf<List<NotificationData>>(emptyList())
        private set

    private var lastNotifId: Int? = null

    fun startPolling(
        userCode: String,
        onNewNotif: (NotificationData) -> Unit
    ) {

        viewModelScope.launch {

            while (true) {

                try {

                    val response =
                        RetrofitInstance.api
                            .getNotifications(userCode)

                    println("NOTIF USER CODE = $userCode")
                    println("NOTIF RESPONSE = $response")
                    println("NOTIF DATA = ${response.data}")

                    println("FULL RESPONSE = $response")

                    val newList = response.data

                    notifList = newList

                    if (newList.isNotEmpty()) {

                        val latest = newList.first()

                        if (
                            lastNotifId != null &&
                            latest.id != lastNotifId
                        ) {

                            onNewNotif(latest)
                        }

                        lastNotifId = latest.id
                    }

                } catch (e: Exception) {

                    e.printStackTrace()
                }

                delay(5000)
            }
        }
    }


    fun markAsRead(id: Int) {
        viewModelScope.launch {
            try {
                RetrofitInstance.api.markAsRead(
                    MarkReadRequest( id)
                )

                notifList = notifList.map {
                    if (it.id == id) it.copy(is_read = 1) else it
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}