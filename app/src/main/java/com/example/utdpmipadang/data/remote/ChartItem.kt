package com.example.utdpmipadang.data.remote

data class ChartItem(
    val date: String,
    val total: Int
)

data class ChartResponse(
    val status: String,
    val data: List<ChartItem>
)