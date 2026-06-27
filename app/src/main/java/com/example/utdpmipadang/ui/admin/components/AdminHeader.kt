package com.example.utdpmipadang.ui.admin.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AdminHeader(
    title: String,
    subtitle: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = Color(0xFFC62828)
    )

    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray
    )
}
