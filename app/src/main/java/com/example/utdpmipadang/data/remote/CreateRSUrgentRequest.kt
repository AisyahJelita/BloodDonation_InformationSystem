package com.example.utdpmipadang.data.remote

data class CreateRSUrgentRequest(

    val patient_name: String,

    val doctor_name: String,

    val request_by: String,

    val blood_type: String,

    val location: String,

    val amount: Int,

    val message: String,

    val hospital_code: String,
    val purpose: String,
    val contact: String
)