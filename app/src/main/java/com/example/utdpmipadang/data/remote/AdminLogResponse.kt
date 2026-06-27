package com.example.utdpmipadang.data.remote

data class AdminLogResponse(
    val status: String,
    val message: String? = null,
    val data: List<AdminLog>
)