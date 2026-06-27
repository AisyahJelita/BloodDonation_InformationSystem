package com.example.utdpmipadang.data.remote

data class AdminCreateUserRequest(

    val name: String,

    val email: String,

    val password: String,

    val phone: String,

    val address: String,

    val role_id: Int,

    val blood_type: String?
)