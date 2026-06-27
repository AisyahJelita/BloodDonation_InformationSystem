package com.example.utdpmipadang.data.remote

data class InputDonorHistoryRequest(
    val user_code: String,
    val donor_date: String,
    val location: String,
    val note: String
)