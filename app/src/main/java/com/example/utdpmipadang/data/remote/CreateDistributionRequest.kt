package com.example.utdpmipadang.data.remote

data class CreateDistributionRequest(

    val request_id: Int,

    val hospital_name: String,

    val hospital_code: String,

    val blood_type: String,

    val amount: Int,

    val distributed_by: String,

    val note: String
)