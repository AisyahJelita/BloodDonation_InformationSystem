package com.example.utdpmipadang.data.remote

data class PMIHistoryItem(

    val type: String,

    val title: String,

    val description: String,

    val status: String,

    val handled_by: String,

    val created_at: String,

    val reason: String?
)