package com.example.utdpmipadang.data.remote

data class DonorHistoryRequest(
    val user_code: String,
    val donor_date: String,
    val location: String,
    val note: String
)