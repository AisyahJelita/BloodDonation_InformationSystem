package com.example.utdpmipadang.data.remote

data class StockHistory(

    val id: Int,

    val blood_type: String,

    val amount: Int,

    val action: String,

    val handled_by: String,

    val reason: String?,

    val created_at: String
)