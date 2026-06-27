package com.example.utdpmipadang.data.remote

data class AddBloodStockRequest(
    val blood_type: String,
    val amount: Int = 1
)