package com.example.utdpmipadang.data.remote

data class BloodDistribution(

    val id: Int,
    val request_id: Int?,
    val blood_type: String,
    val amount: Int,
    val distribution_type: String,
    val hospital_name: String,
    val hospital_code: String?,
    val reject_reason: String?,
    val distributed_by: String,
    val distributed_at: String,
    val receiver_name: String?,
    val received_at: String?,
    val status: String,
    val note: String?,
    val patient_name: String? = "",
    val doctor_name: String? = "",
    val request_by: String? = "",
    val contact: String? = "",
    val message: String? = "",
)