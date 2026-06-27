package com.example.utdpmipadang.data.remote

data class RegisteredEventsResponse(

    val status: String,

    val data: List<Int> = emptyList(),

    val message: String? = null
)