package com.example.utdpmipadang.data.remote

data class AdminUser(

    val id: Int,

    val user_code: String?,

    val name: String?,

    val email: String?,

    val phone: String?,

    val address: String?,

    val role_id: Int?,

    val role: String?,
    val blood_type: String?,

    val created_at: String?
)