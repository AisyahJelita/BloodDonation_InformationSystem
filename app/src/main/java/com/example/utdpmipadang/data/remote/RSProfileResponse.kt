package com.example.utdpmipadang.data.remote

data class RSProfileResponse(

    val status: String,

    val data: RSProfile?
)

data class RSProfile(

    val user_code: String,

    val name: String,

    val email: String,

    val phone: String?,

    val address: String?,

    val photo_url: String?
)