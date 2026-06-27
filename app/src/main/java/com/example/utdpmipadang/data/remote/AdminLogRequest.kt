package com.example.utdpmipadang.data.remote

data class AdminLogRequest(
    val admin_id: Int,
    val action: String,
    val description: String
)