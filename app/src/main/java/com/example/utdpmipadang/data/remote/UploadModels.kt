package com.example.utdpmipadang.data.remote

// 🔥 RESPONSE UPLOAD FOTO
data class UploadResponse(
    val status: String,
    val photo_url: String?
)

// 🔥 REQUEST UPDATE PROFILE
data class UpdateProfileRequest(
    val user_code: String,
    val name: String,
    val phone: String,
    val address: String
)

// 🔥 RESPONSE UMUM
data class BasicResponse(
    val status: String,
    val message: String
)