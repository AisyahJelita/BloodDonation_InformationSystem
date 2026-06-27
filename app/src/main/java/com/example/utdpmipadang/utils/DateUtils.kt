package com.example.utdpmipadang.utils

import java.text.SimpleDateFormat
import java.util.*

fun convertDateToMillis(date: String?): Long {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sdf.parse(date ?: "")?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}