package com.example.utdpmipadang.data.remote

data class DistributionReportItem(
    val hospital_name: String,
    val blood_type: String,
    val amount: Int,
    val received_at: String
)