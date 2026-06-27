package com.example.utdpmipadang.data.remote

data class ManualDistributionRequest(

    val hospital_code: String,

    val hospital_name: String,

    val distributed_by: String,

    val note: String,

    val bloods: List<ManualBloodRequest>
)

data class ManualBloodRequest(

    val blood_type: String,

    val amount: Int
)