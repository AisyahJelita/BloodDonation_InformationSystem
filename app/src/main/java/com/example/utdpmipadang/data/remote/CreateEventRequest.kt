package com.example.utdpmipadang.data.remote

data class CreateEventRequest(

    val title: String,

    val location: String,

    val description: String,

    val start_datetime: String,

    val end_datetime: String,

    val created_by: String
)