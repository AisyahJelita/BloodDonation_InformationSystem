package com.example.utdpmipadang.data.remote

data class ApproveRequest(
    val id: Int,
    val handled_by: String,
    val handled_at: String
)

data class RejectRequest(
    val id: Int,
    val handled_by: String,
    val handled_at: String,
    val reason: String
)