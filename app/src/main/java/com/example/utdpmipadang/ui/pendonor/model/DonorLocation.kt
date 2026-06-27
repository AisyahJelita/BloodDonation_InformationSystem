package com.example.utdpmipadang.ui.pendonor.model

data class DonorLocation(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distance: String = "--km"
)


