package com.example.utdpmipadang.data.remote

data class DashboardStats(
    val total: Int,
    val pending: Int,
    val approved: Int,
    val rejected: Int
)

data class DashboardStatsResponse(
    val status: String,
    val data: DashboardStats
)