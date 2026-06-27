package com.example.utdpmipadang.data.remote

import com.google.gson.annotations.SerializedName

// 🔴 ROOT RESPONSE
data class DashboardResponse(
    val status: String,
    val data: DashboardData
)

// 🔴 MAIN DATA
data class DashboardData(
    val profile: Profile?,
    val stock: List<Stock>?,
    val events: List<Event>?,
    val urgent: List<Urgent>?
)

// 🔴 PROFILE USER
data class Profile(
    val name: String?,

    @SerializedName("blood_type")
    val bloodType: String?,

    @SerializedName("last_donor_date")
    val lastDonorDate: String?,

    val photo_url: String?
)

// 🔴 STOCK DARAH
data class Stock(
    val id: String,

    @SerializedName("blood_type")
    val bloodType: String,

    val stock: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// 🔴 EVENT
data class Event(

    val id: Int,

    val title: String?,

    val location: String?,

    val description: String?,

    val start_datetime: String?,

    val end_datetime: String?,

    val status: String?,


    @SerializedName("created_at")
    val createdAt: String
)

// 🔴 URGENT REQUEST
data class Urgent(
    val id: String,

    @SerializedName("blood_type")
    val bloodType: String,

    val location: String,
    val message: String,
    val status: String,

    @SerializedName("created_at")
    val createdAt: String
)