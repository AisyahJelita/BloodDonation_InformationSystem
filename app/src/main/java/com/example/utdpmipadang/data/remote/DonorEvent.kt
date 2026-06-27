package com.example.utdpmipadang.data.remote

data class DonorEvent(

    val id: Int,

    val title: String?,

    val location: String?,

    val description: String?,

    val start_datetime: String?,

    val end_datetime: String?,

    val created_by: String?,

    val status: String?,

    val created_at: String?
)