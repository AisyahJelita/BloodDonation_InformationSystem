package com.example.utdpmipadang.data.remote

data class HistoryResponse(
    val status: String,
    val data: List<HistoryItem>
)
data class HistoryItem(
    val id: String,
    val user_code: String,
    val date: String,
    val location: String,
    val status: String
)