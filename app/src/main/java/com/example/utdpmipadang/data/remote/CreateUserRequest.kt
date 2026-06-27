package com.example.utdpmipadang.data.remote

data class CreateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val role_id: Int,
    val phone: String,
    val address: String,
    val blood_type: String? = null
)