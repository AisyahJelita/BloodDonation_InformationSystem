package com.example.utdpmipadang.data.remote

data class UpdateStockRequest(

    val blood_type: String,

    val amount: Int,

    val action: String,

    val handled_by: String,

    val reason: String? = null
)