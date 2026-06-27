package com.example.utdpmipadang.data.remote

data class ConfirmDonorParticipantRequest(

    val participant_id: Int,

    val user_code: String,

    val blood_type: String,

    val location: String,

    val note: String
)