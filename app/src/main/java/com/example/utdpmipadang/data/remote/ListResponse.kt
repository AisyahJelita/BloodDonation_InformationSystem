package com.example.utdpmipadang.data.remote

data class ListResponse<T>(
    val status: String,
    val data: List<T>
)