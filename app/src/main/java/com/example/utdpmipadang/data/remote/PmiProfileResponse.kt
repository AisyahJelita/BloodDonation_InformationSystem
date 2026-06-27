package com.example.utdpmipadang.data.remote

data class PmiProfileResponse(
    val status: String,
    val data: PmiProfile
)

data class PmiProfile(
    val user_code: String,
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val photo_url: String = ""

)

