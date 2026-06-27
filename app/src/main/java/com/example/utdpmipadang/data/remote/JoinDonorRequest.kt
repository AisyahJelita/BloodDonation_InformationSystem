package com.example.utdpmipadang.data.remote

data class JoinDonorRequest(

    val request_id: Int,
    val user_code: String,
    val name: String,
    val blood_type: String,
    val donor_type: String = "URGENT"
)