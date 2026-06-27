package com.example.utdpmipadang.data.remote

data class NotificationData(

    val id: Int,

    val title: String? = "",

    val message: String? = "",

    val type: String? = "",

    val is_read: Int = 0,

    val created_at: String? = ""
)