package com.example.utdpmipadang.data.remote

data class AdminUpdateUserRequest(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    var blood_type: String,
    val address: String
)