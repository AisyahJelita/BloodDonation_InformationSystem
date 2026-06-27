package com.example.utdpmipadang.data.remote

data class PendingDonorResponse(

    val status: String,

    val pending: Boolean,

    val donor_type: String,

    val reference_id: Int
)