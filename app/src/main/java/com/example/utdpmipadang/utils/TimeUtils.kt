package com.example.utdpmipadang.utils

import java.text.SimpleDateFormat
import java.util.*

fun formatTimeAgo(dateString: String): String {
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = format.parse(dateString)

        val now = Date()
        val diff = now.time - (date?.time ?: 0)

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        when {
            seconds < 60 -> "Baru saja"
            minutes < 60 -> "$minutes menit lalu"
            hours < 24 -> "$hours jam lalu"
            days < 7 -> "$days hari lalu"
            else -> SimpleDateFormat("dd MMM yyyy", Locale("id")).format(date!!)
        }

    } catch (e: Exception) {
        dateString
    }
}
fun getDayCategory(time: String): String {
    return when {
        time.contains("menit") || time.contains("detik") || time.contains("jam") -> "Hari Ini"
        time.contains("1 hari") -> "Kemarin"
        else -> "Sebelumnya"
    }
}