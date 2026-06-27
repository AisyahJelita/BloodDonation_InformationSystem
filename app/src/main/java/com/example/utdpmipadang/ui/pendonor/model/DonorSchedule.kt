package com.example.utdpmipadang.ui.pendonor.model

data class DonorSchedule(

    val id: Int,

    val title: String,

    val location: String,

    val startDate: String,

    val endDate: String,

    val description: String,

    val type: String,

    val isRegistered: Boolean = false
)