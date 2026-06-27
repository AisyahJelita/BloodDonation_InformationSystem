package com.example.utdpmipadang.ui.pmi.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PMIHeader() {
    Column {
        Text(
            text = "Dashboard PMI",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFC62828)
        )

        Spacer(modifier = androidx.compose.ui.Modifier.height(4.dp))

        Text(
            text = "Monitoring Stok Darah",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}
