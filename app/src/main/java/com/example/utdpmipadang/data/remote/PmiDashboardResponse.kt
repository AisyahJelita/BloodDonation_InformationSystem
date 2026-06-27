package com.example.utdpmipadang.data.remote

data class PmiDashboardResponse(
    val status: String,
    val data: PmiDashboardData
)

data class PmiDashboardData(
    val total_donor_today: Int,
    val total_request: Int,
    val total_approved: Int,
    val total_stock: Int
)