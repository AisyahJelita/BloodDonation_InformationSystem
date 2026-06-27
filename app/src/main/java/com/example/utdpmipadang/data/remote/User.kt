package com.example.utdpmipadang.data.remote

data class User(

    val id: Int,

    val user_code: String,

    val name: String,

    val email: String,

    val phone: String?,

    val address: String?,

    val role_id: Int,

    val role: String?,

    val created_at: String?
)