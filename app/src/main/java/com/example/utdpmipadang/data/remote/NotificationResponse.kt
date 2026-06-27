package com.example.utdpmipadang.data.remote

data class NotificationResponse(

    val status: String,

    val data: List<NotificationData>
)

data class NotificationApi(

    val id: Int,

    val title: String? = "",

    val message: String? = "",

    val type: String? = "",

    val is_read: Int = 0,

    val created_at: String? = ""
)