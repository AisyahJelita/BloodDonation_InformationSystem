package com.example.utdpmipadang.data.remote

data class RegisterEventRequest(

    val user_code: String,

    val event_id: Int,

    val donor_type: String
)