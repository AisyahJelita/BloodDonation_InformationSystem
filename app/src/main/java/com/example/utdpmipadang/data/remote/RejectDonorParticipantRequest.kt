package com.example.utdpmipadang.data.remote

data class RejectDonorParticipantRequest(

    val participant_id: Int,
    val reason: String
)