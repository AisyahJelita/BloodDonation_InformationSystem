package com.example.utdpmipadang.data.remote

data class BloodStockHistory(
    val blood_type: String,
    val amount: Int,
    val change_type: String,
    val created_at: String,
    val handled_by: String,
    val reason: String?
)