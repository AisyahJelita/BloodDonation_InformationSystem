package com.example.utdpmipadang.data.remote

data class BloodDistributionReportItem(
    val hospital_name: String,
    val blood_type: String,
    val amount: Int,
    val time: String
)