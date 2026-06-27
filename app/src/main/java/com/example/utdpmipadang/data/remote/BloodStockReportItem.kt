package com.example.utdpmipadang.data.remote

data class BloodStockReportItem(
    val blood_type: String,
    val amount: Int,
    val keterangan: String, // Tambah / Kurang
    val created_at: String,
    val handled_by: String,
    val reason: String?
)