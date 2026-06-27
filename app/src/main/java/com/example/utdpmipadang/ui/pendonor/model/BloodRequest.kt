package com.example.utdpmipadang.ui.pendonor.model

data class BloodRequest(
    val id: Int,
    val patient_name: String,
    val bloodtype: String,
    val location: String,
    val amount: Int,
    val status: String, // "URGENT" / "NORMAL"
    val contact: String,
    val message: String, // 🔥 TAMBAHAN
    val created_at: String
)