package com.example.utdpmipadang.data.remote

data class ProfileResponse(
    val status: String,
    val data: ProfileData?
)

data class ProfileData(
    val name: String?,
    val email: String?,
    val phone: String?,
    val address: String?,
    val blood_Type: String?,
    val photo_url: String?,
    val last_donor_date: String?
)