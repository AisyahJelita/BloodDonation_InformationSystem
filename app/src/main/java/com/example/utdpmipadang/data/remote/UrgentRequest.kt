package com.example.utdpmipadang.data.remote

data class UrgentRequest(
    val id: Int,
    val patient_name: String,

    val doctor_name: String?,   // ✅ nullable
    val request_by: String?,    // ✅ nullable
    val purpose: String?,       // ✅ nullable

    val blood_type: String,
    val location: String,
    val amount: Int?,

    val contact: String?,       // ✅ nullable
    val message: String?,       // ✅ nullable

    val status: String,

    val reject_reason: String?,
    val handled_by: String?,
    val handled_at: String?,

    val created_at: String,
    val fulfilled_amount: Int?,
    val hospital_name: String?,
    val hospital_code: String?,



)

data class UrgentResponse(
    val status: String,
    val data: List<UrgentRequest>
)