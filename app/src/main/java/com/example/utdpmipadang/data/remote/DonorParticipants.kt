package com.example.utdpmipadang.data.remote

data class DonorParticipant(

    val id: Int,

    val request_id: Int?,

    val user_code: String,

    val name: String,

    val blood_type: String,

    val status: String,

    val created_at: String? = null,

    val donated_at: String? = null,

    val completed_at: String? = null,

    val verified_by: String? = null,

    val note: String? = null,

    val donor_type: String? = null,

    val event_id: Int? = null,

    val title: String? = null,

    val location: String? = null,

    val start_datetime: String? = null,

    val end_datetime: String? = null
)