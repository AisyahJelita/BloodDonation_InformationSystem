package com.example.utdpmipadang.data.remote

data class RSHistoryResponse(

    val status: String,

    val requests: List<UrgentRequest>,

    val distributions: List<BloodDistribution>
)