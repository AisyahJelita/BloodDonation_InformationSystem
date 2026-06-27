package com.example.utdpmipadang.ui.pendonor.model

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val time: String,
    val type: String,
    val isRead: Int
)