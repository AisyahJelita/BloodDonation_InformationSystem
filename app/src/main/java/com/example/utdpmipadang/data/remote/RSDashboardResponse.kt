package com.example.utdpmipadang.data.remote

data class RSDashboardResponse(

    val status: String,

    val request_aktif: Int,

    val menunggu: Int,

    val last_request: LastRequest?
)