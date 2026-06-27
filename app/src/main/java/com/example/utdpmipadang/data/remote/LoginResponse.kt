package com.example.utdpmipadang.data.remote

data class LoginResponse(
    val name: String,
    val status: String,
    val message: String,
    val data: UserData?
)

data class UserData(
    val user_code: String,
    val name: String,
    val role_id: Int
)